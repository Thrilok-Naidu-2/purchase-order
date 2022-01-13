package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.configuration.DozerConfig;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.factory.PurchaseOrderEventDataFactory;
import com.marksandspencer.extractor.handler.event.PurchaseOrderEventHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.dozer.DozerBeanMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

    private static final String msgID ="0000001973340375";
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

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String productOutputEventTopic;

    private static final String PURCHASE_ORDER_ID = "4033565746";

    private PurchaseOrderEventData expectedPurchaseOrderEventData;

    private static final String PO_INPUT_SAMPLE_JSON = "purchase-order-msg.json";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String TIMESTAMP = "2018-12-17T00:32:07Z";

    @Autowired
    private Listener poListener;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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

    @Test
    public void shouldSendProductEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productOutputEventTopic));

        final String productInputEvent = FileUtils.readFile(PO_INPUT_SAMPLE_JSON);
        putMessageOnKafka(topic, productInputEvent);
        poListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedProductEvent = consumer.poll(Duration.ofMillis(1000));
            if (receivedProductEvent.count() == 0) {
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }
            assertEquals(receivedProductEvent.isEmpty() , false);
            pollKafkaTopicAndAssertEventData(receivedProductEvent);

            consumer.commitAsync();

        }

        consumer.close();
    }

    private void putMessageOnKafka(String topic, final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(this.topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductEvent) throws InterruptedException, IOException {
        assertNotNull(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0), "Product Event not sent");
        PurchaseOrderEventData poEventData = new ObjectMapper().readValue(receivedProductEvent.records(new TopicPartition(productOutputEventTopic, 0)).get(0).value(), PurchaseOrderEventData.class);
        assertEventData(poEventData);
    }

    private void assertEventData(PurchaseOrderEventData poEventData) {
        //testOutputEventSchema(poEventData);
        assertEquals(msgID, poEventData.getMessageId());
    }

}
