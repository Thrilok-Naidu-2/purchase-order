package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.factory.PurchaseOrderFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class AcceptanceTest {

	@Autowired
	private Listener listener;

	@Autowired
	private PurchaseOrderRepository purchaseOrderRepository;

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Value("${kafka.topic}")
	private String topic;

	@Value("${spring.kafka.listener.poll-timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<PurchaseOrderMsg, String> template;

	private static final String PURCHASE_ORDER_ID = "0000000011600593";

	private static final String PURCHASE_ORDER_ID_2 = "0000000011600564";

	private PurchaseOrder expectedPurchaseOrder;

	private static final String PO_SAMPLE_JSON = "purchase-order-msg.json";

	private static final String PO_INVALID_JSON = "purchase-order-msg-invalid-json.json";

	private static final String PO_INVALID_ENUM_MSG_TYPE = "purchase-order-msg-invalid-enum.json";

	private static final String PO_INVALID_DATE_FORMAT = "purchase-order-msg-invalid-dateformat.json";

	private static final String PO_INVALID_TIMESTAMP = "purchase-order-msg-invalid-timestamp.json";

	private static final String PO_SAMPLE_JSON_UPDATED = "purchase-order-msg-updated.json";

	private static final String PO_SAMPLE_JSON_2 = "purchase-order-msg-2.json";

	private static final String PO_SAMPLE_JSON_OUT_OF_SEQUENCE = "purchase-order-msg-old-timestamp.json";

	private static final String UPDATED_CORELATION_ID = "000000001588853";

	private static final String TIMESTAMP = "2018-10-05T04:22:56Z";

	@BeforeClass
	public static void setUpBeforeClass() {
		System.setProperty("spring.kafka.bootstrap-servers", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<PurchaseOrderMsg, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@Before
	public void setUp() throws Exception {
		expectedPurchaseOrder = PurchaseOrderFactory.createPurchaseOrderForIdAndTimestamp(PURCHASE_ORDER_ID, TIMESTAMP);
	}

	@After
	public void tearDown() {
		purchaseOrderRepository.deleteAll();
	}

	@Test
	public void shouldSavePurchaseOrderRecord() throws InterruptedException {
		addMessageToKafkaFromFile(PO_SAMPLE_JSON);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message to be saved",
				() -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
				() -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDb.getCorrelationId()),
				() -> assertEquals(1, getPurchaseOrderCountFromDB()));
	}

	@Test
	public void shouldUpdatePurchaseOrderRecord() throws InterruptedException {
		addMessageToKafkaFromFile(PO_SAMPLE_JSON);
		addMessageToKafkaFromFile(PO_SAMPLE_JSON_UPDATED);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message to be Updated",
				() -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
				() -> assertEquals(UPDATED_CORELATION_ID, purchaseOrderFromDb.getCorrelationId()),
				() -> assertEquals(1, getPurchaseOrderCountFromDB()));
	}

	@Test
	public void shouldSaveTwoPurchaseOrderRecords() throws InterruptedException {
		addMessageToKafkaFromFile(PO_SAMPLE_JSON);
		addMessageToKafkaFromFile(PO_SAMPLE_JSON_2);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		PurchaseOrder purchaseOrderFromDbNew = getPurchaseOrderFromDb(PURCHASE_ORDER_ID_2);
		assertAll("Testing Two Purchase Order messages to be saved",
				() -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
				() -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDb.getCorrelationId()),
				() -> assertEquals(PURCHASE_ORDER_ID_2, purchaseOrderFromDbNew.getOrderNumber()),
				() -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDbNew.getCorrelationId()),
				() -> assertEquals(2, getPurchaseOrderCountFromDB()));
	}

	@Test
	public void shouldNotSavePurchaseOrderRecordForInvalidJson() throws InterruptedException {
		addMessageToKafkaFromFile(PO_INVALID_JSON);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message Not being saved for invalid json data",
				() -> assertEquals(0, getPurchaseOrderCountFromDB()),
				() -> assertNull(purchaseOrderFromDb));
	}

	@Test
	public void shouldNotSavePurchaseOrderRecordForInvalidMsgType() throws InterruptedException {
		addMessageToKafkaFromFile(PO_INVALID_ENUM_MSG_TYPE);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message Not being saved for invalid json data - enum type",
				() -> assertEquals(0, getPurchaseOrderCountFromDB()),
				() -> assertNull(purchaseOrderFromDb));
	}

	@Test
	public void shouldNotSavePurchaseOrderRecordForInvalidDateFormat() throws InterruptedException {
		addMessageToKafkaFromFile(PO_INVALID_DATE_FORMAT);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message Not being saved for invalid json data - date format",
				() -> assertEquals(0, getPurchaseOrderCountFromDB()),
				() -> assertNull(purchaseOrderFromDb));
	}

	@Test
	public void shouldNotSavePurchaseOrderRecordForInvalidTimeStamp() throws InterruptedException {
		addMessageToKafkaFromFile(PO_INVALID_TIMESTAMP);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Purchase Order message Not being saved for invalid json data - timestamp",
				() -> assertEquals(0, getPurchaseOrderCountFromDB()),
				() -> assertNull(purchaseOrderFromDb));
	}

	@Test
	public void shouldNotUpdatePurchaseOrderWithOutOfSequenceMessage() throws InterruptedException {
		addMessageToKafkaFromFile(PO_SAMPLE_JSON);
		addMessageToKafkaFromFile(PO_SAMPLE_JSON_OUT_OF_SEQUENCE);
		PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
		assertAll("Testing Two Purchase Order messages to be saved",
				() -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
				() -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDb.getCorrelationId()),
				() -> assertEquals(1, getPurchaseOrderCountFromDB()));
	}

	private int getPurchaseOrderCountFromDB() {
		return purchaseOrderRepository.findAll().size();
	}

	private PurchaseOrder getPurchaseOrderFromDb(final String purchaseOrderId) {
		return purchaseOrderRepository.findById(purchaseOrderId).orElse(null);
	}

	private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}

	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		listener.resetLatch();
	}
}
