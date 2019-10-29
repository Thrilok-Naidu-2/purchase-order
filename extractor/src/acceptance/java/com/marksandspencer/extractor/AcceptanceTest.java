package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.factory.PurchaseOrderFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
public class AcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private PurchaseOrderReconRepository purchaseOrderReconRepository;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${spring.kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<PurchaseOrderMsg, String> template;

    private static final String PURCHASE_ORDER_ID = "4033565746";

    private static final String PURCHASE_ORDER_ID_2 = "4033565747";

    private PurchaseOrder expectedPurchaseOrder;

    private PurchaseOrderRecon expectedPurchaseOrderRecon;

    private static final String PO_SAMPLE_JSON = "purchase-order-msg.json";

    private static final String PO_INVALID_JSON = "purchase-order-msg-invalid-json.json";

    private static final String PO_INVALID_ENUM_MSG_TYPE = "purchase-order-msg-invalid-enum.json";

    private static final String PO_INVALID_DATE_FORMAT = "purchase-order-msg-invalid-dateformat.json";

    private static final String PO_INVALID_TIMESTAMP = "purchase-order-msg-invalid-timestamp.json";

    private static final String PO_SAMPLE_JSON_UPDATED = "purchase-order-msg-updated.json";

    private static final String PO_SAMPLE_JSON_UPDATED_SAME_TIMESTAMP = "purchase-order-msg-updated-same-timestamp.json";

    private static final String PO_SAMPLE_JSON_2 = "purchase-order-msg-2.json";

    private static final String PO_SAMPLE_JSON_OUT_OF_SEQUENCE = "purchase-order-msg-old-timestamp.json";

    private static final String UPDATED_CORELATION_ID = "0000000011600594";

    private static final String UPDATED_MESSAGE_ID = "0000002231217781";

    private static final String TIMESTAMP = "2018-12-17T00:32:07Z";

    private static final String CREATED_TIMESTAMP = "2018-12-17T00:32:07";

    private static final String PO_MESSAGE_ID = "0000002231217780";

    private KafkaTemplate<PurchaseOrderMsg, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<PurchaseOrderMsg, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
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
        expectedPurchaseOrder = PurchaseOrderFactory.createPurchaseOrderForIdAndTimestamp(PURCHASE_ORDER_ID, TIMESTAMP);
        expectedPurchaseOrderRecon = PurchaseOrderFactory.createPurchaseOrderRecon(PO_MESSAGE_ID, CREATED_TIMESTAMP);
    }

    @AfterEach
    public void tearDown() {
        purchaseOrderRepository.deleteAll();
        purchaseOrderReconRepository.deleteAll();
    }

    @Test
    @DisplayName("Test case to verify Record saved for valid PurchaseOrder JSON")
    public void shouldSavePurchaseOrderRecord() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message to be saved",
                () -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
                () -> assertEquals(expectedPurchaseOrder.getBusinessUnit(), purchaseOrderFromDb.getBusinessUnit()),
                () -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDb.getCorrelationId()),
                () -> assertEquals(1, getPurchaseOrderCountFromDB()));
    }

    @Test
    @DisplayName("Test case to verify Record saved and then updated for valid PurchaseOrder JSON")
    public void shouldUpdatePurchaseOrderRecord() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        addMessageToKafkaFromFile(PO_SAMPLE_JSON_UPDATED);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message to be Updated",
                () -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
                () -> assertEquals(UPDATED_CORELATION_ID, purchaseOrderFromDb.getCorrelationId()),
                () -> assertEquals(UPDATED_MESSAGE_ID, purchaseOrderFromDb.getMessageId()),
                () -> assertEquals(1, getPurchaseOrderCountFromDB()));
    }

    @Test
    @DisplayName("Test case to verify Record saved and then updated for valid PurchaseOrder JSON With Same Timestamp, higher messageId")
    public void shouldUpdatePurchaseOrderRecordForSameTimestamp() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        addMessageToKafkaFromFile(PO_SAMPLE_JSON_UPDATED_SAME_TIMESTAMP);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message to be Updated",
                () -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
                () -> assertEquals(UPDATED_CORELATION_ID, purchaseOrderFromDb.getCorrelationId()),
                () -> assertEquals(UPDATED_MESSAGE_ID, purchaseOrderFromDb.getMessageId()),
                () -> assertEquals(1, getPurchaseOrderCountFromDB()));
    }

    @Test
    @DisplayName("Test case to verify multiple records saved for both valid PurchaseOrder JSON")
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
    @DisplayName("Test case to verify Record is not saved for invalid PurchaseOrder JSON")
    public void shouldNotSavePurchaseOrderRecordForInvalidJson() throws InterruptedException {
        addMessageToKafkaFromFile(PO_INVALID_JSON);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message Not being saved for invalid json data",
                () -> assertEquals(0, getPurchaseOrderCountFromDB()),
                () -> assertNull(purchaseOrderFromDb));
    }

    @Test
    @DisplayName("Test case to verify Record is not saved for PurchaseOrder JSON with invalid enum")
    public void shouldNotSavePurchaseOrderRecordForInvalidMsgType() throws InterruptedException {
        addMessageToKafkaFromFile(PO_INVALID_ENUM_MSG_TYPE);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message Not being saved for invalid json data - enum type",
                () -> assertEquals(0, getPurchaseOrderCountFromDB()),
                () -> assertNull(purchaseOrderFromDb));
    }

    @Test
    @DisplayName("Test case to verify Record is not saved for valid PurchaseOrder JSON with invalid date format")
    public void shouldNotSavePurchaseOrderRecordForInvalidDateFormat() throws InterruptedException {
        addMessageToKafkaFromFile(PO_INVALID_DATE_FORMAT);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message Not being saved for invalid json data - date format",
                () -> assertEquals(0, getPurchaseOrderCountFromDB()),
                () -> assertNull(purchaseOrderFromDb));
    }

    @Test
    @DisplayName("Test case to verify Record is not saved for valid PurchaseOrder JSON with invalid timestamp")
    public void shouldNotSavePurchaseOrderRecordForInvalidTimeStamp() throws InterruptedException {
        addMessageToKafkaFromFile(PO_INVALID_TIMESTAMP);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Purchase Order message Not being saved for invalid json data - timestamp",
                () -> assertEquals(0, getPurchaseOrderCountFromDB()),
                () -> assertNull(purchaseOrderFromDb));
    }

    @Test
    @DisplayName("Test case to verify Record is not updated for out of sequence (old) PurchaseOrder JSON")
    public void shouldNotUpdatePurchaseOrderWithOutOfSequenceMessage() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        addMessageToKafkaFromFile(PO_SAMPLE_JSON_OUT_OF_SEQUENCE);
        PurchaseOrder purchaseOrderFromDb = getPurchaseOrderFromDb(PURCHASE_ORDER_ID);
        assertAll("Testing Two Purchase Order messages to be saved",
                () -> assertEquals(expectedPurchaseOrder.getOrderNumber(), purchaseOrderFromDb.getOrderNumber()),
                () -> assertEquals(expectedPurchaseOrder.getCorrelationId(), purchaseOrderFromDb.getCorrelationId()),
                () -> assertEquals(1, getPurchaseOrderCountFromDB()));
    }

    @Test
    public void shouldSavePurchaseOrderReconRecord() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        PurchaseOrderRecon purchaseOrderReconFromDb = getPurchaseOrderReconFromDb(PO_MESSAGE_ID);
        assertAll("Testing Purchase Order Recon message to be saved",
                () -> assertEquals(expectedPurchaseOrderRecon.getMessageId(), purchaseOrderReconFromDb.getMessageId()),
                () -> assertEquals(expectedPurchaseOrderRecon.getOrderNumber(), purchaseOrderReconFromDb.getOrderNumber()),
                () -> assertEquals(1L, getPurchaseOrderReconCountFromDB()));
    }

    @Test
    public void shouldSavePurchaseOrderReconWhenOutOfSequenceMessage() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        addMessageToKafkaFromFile(PO_SAMPLE_JSON_OUT_OF_SEQUENCE);
        assertAll("Testing Two Purchase Order Recon messages to be saved",
                () -> assertEquals(2L, getPurchaseOrderReconCountFromDB()));
    }

    private int getPurchaseOrderCountFromDB() {
        return purchaseOrderRepository.findAll().size();
    }

    private long getPurchaseOrderReconCountFromDB() {
        return purchaseOrderReconRepository.count();
    }

    private PurchaseOrder getPurchaseOrderFromDb(final String purchaseOrderId) {
        return purchaseOrderRepository.findById(purchaseOrderId).orElse(null);
    }

    private PurchaseOrderRecon getPurchaseOrderReconFromDb(final String messageId) {
        return purchaseOrderReconRepository.findById(messageId).orElse(null);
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
