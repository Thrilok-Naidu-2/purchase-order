package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
public class MessageProcessingAcceptanceTest {

	private static final String FILE_NAME_PURCHASE_ORDER_MANIFEST = "sample-I0180.xml";

	public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_MD_INTERFACE_MISSING = "sample-I0180-mdinterface-missing.xml";

	public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0180-daterange-exceeds-maximum.xml";

	public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_INVALID_FRANCHISE_NAME = "sample-I0180-invalid-franchise.xml";

	private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

	private static final String INTERFACE_NAME = "I0180";

	@Value("${kafka.topic}")
	private String topic;

	@Value("${spring.kafka.listener.poll-timeout}")
	private int kafkaTimeout;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener purchaseOrderExtractor;

	@Autowired
	private DataIntegrityRepository dataIntegrityRepository;


	@Autowired
	private EmbeddedKafkaBroker embeddedKafka;


	private static KafkaTemplate<DataIntegrityResult, String> template;

	private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

	private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
		Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
		ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		return new KafkaTemplate<>(pf);
	}

	@BeforeAll
	public static void beforeAll() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@BeforeEach
	public void setUp() throws Exception {
		this.template = buildKafkaTemplate();
		this.template.setDefaultTopic(topic);
	}

    @AfterEach
	public void tearDown() {
		final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
		for (String id : ids) {
			dataIntegrityRepository.deleteById(id);
		}
	}

	@Test
	public void shouldAddOneDataIntegrityResultsForPurchaseOrderFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(1);
		assertPurcahseorderData();
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_LOCATION);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
		assertLocationData();
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST_MD_INTERFACE_MISSING);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST_INVALID_FRANCHISE_NAME);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}

	private void getDataIntegrityResultsList() {
		dataIntegrityResults = dataIntegrityRepository.findAll();
	}


	private void assertPurcahseorderData() {
		assertEquals(INTERFACE_NAME, dataIntegrityResults.get(0).getInterfaceType());
		assertEquals("ORDERS05_0000001972123330", dataIntegrityResults.get(0).getSourceTransactionId());
		assertEquals(3, dataIntegrityResults.get(0).getMissingIdocsInEs().size());
	}


	private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
		assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
	}

	private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}


	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		purchaseOrderExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		purchaseOrderExtractor.resetLatch();

	}


	private Set<String> getUniqueSourceTransactionIdsFromMessages() {
		final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
		return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
	}

	private void assertLocationData() {
		assertEquals(0, dataIntegrityResults.size());
	}

}
