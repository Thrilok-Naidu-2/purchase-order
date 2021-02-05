package com.marksandspencer.extractor;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.configuration.DozerConfig;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.factory.PurchaseOrderEventDataFactory;
import com.marksandspencer.extractor.handler.event.PurchaseOrderEventHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import com.marksandspencer.utils.files.FileUtils;
import org.dozer.DozerBeanMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.concurrent.TimeUnit;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    DozerConfig dozerConfig;

    @Autowired
    DozerBeanMapper dozerBeanMapper;

    @Autowired
    PurchaseOrderEventHandler purchaseOrderEventHandler;

    @MockBean(name = "kafkaCloudEventService")
    KafkaCloudEventService kafkaCloudEventService;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    private static final String PURCHASE_ORDER_ID = "4033565746";

    private PurchaseOrderEventData expectedPurchaseOrderEventData;

    private static final String PO_SAMPLE_JSON = "purchase-order-msg.json";


    private static final String TIMESTAMP = "2018-12-17T00:32:07Z";

    @BeforeAll
    public static void beforeAll() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() throws Exception {
        KAFKA_CONTAINER_EXTENSION.createProducer();
        expectedPurchaseOrderEventData = PurchaseOrderEventDataFactory.createPurchaseOrderForIdAndTimestamp(PURCHASE_ORDER_ID, TIMESTAMP);
    }

    @AfterEach
    public void tearDown() {
        //tear down
    }

    @Test
    @DisplayName("Test case to verify event generated for valid PurchaseOrder JSON")
    public void shouldGeneratePurchaseOrderEvent() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_JSON);
        //read message from destination event topic and verify
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }
}
