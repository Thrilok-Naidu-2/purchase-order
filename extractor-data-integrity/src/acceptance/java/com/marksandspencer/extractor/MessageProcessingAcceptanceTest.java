package com.marksandspencer.extractor;

import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest extends AcceptanceTest {

    private static final String FILE_NAME_PURCHASE_ORDER_MANIFEST = "sample-I0180.xml";

    public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_MD_INTERFACE_MISSING = "sample-I0180-mdinterface-missing.xml";

    public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0180-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_PURCHASE_ORDER_MANIFEST_INVALID_FRANCHISE_NAME = "sample-I0180-invalid-franchise.xml";

    private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

    private static final String INTERFACE_NAME = "I0180";

    @Autowired
    private KafkaMessageParser kafkaMessageParser;


    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
        dataIntegrityRepository.deleteBySourceTransactionIdIn(new ArrayList<>(ids));
    }

    @Test
    public void shouldAddOneDataIntegrityResultsForPurchaseOrderFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(1);
        assertPurchaseorderData();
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


    private void assertPurchaseorderData() {
        assertEquals(INTERFACE_NAME, dataIntegrityResults.get(0).getInterfaceType());
        assertEquals("ORDERS05_ORDERS_0000001972123330", dataIntegrityResults.get(0).getSourceTransactionId());
        assertEquals(4, dataIntegrityResults.get(0).getMissingIdocsInES().size());
    }


    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }


    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
    }

    private void assertLocationData() {
        assertEquals(0, dataIntegrityResults.size());
    }

}
