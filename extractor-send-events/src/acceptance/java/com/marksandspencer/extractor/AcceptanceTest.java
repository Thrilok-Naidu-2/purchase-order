package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEvent;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.factory.PurchaseOrderEventDataFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

    private static final String msgID = "0000002231217780";

    @Autowired
    private Listener listener;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    @Value("${kafkaeventhub.kafka.topic}")
    private String purchaseOrderOutputEventTopic;

    private static final String PURCHASE_ORDER_ID = "4033565746"; 

    private PurchaseOrderEventData expectedPurchaseOrderEventData;

    private static final String PO_INPUT_SAMPLE_JSON = "purchase-order-msg.json";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String TIMESTAMP = "2018-12-17T00:32:07Z";

    private static final String OUTPUT_EVENT_SCHEMA = "po-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "po-event-invalid-sample.json";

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
        //expectedPurchaseOrderEventData = PurchaseOrderEventDataFactory.createPurchaseOrderForIdAndTimestamp(PURCHASE_ORDER_ID, TIMESTAMP);
    }

    @Test
    public void shouldSendPOEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(purchaseOrderOutputEventTopic));

        final String POInputEvent = FileUtils.readFile(PO_INPUT_SAMPLE_JSON);
        putMessageOnKafka(topic, POInputEvent);
        poListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPOEvent = consumer.poll(Duration.ofMillis(1000));
            if (receivedPOEvent.count() == 0) {
                System.out.println("no message");
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }
            assertEquals(receivedPOEvent.isEmpty() , false);
            pollKafkaTopicAndAssertEventData(receivedPOEvent);

            consumer.commitAsync();

        }

        consumer.close();
    }

    private void putMessageOnKafka(String topic, final String message) throws InterruptedException {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPOEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPOEvent.records(new TopicPartition(purchaseOrderOutputEventTopic, 0)).get(0), "Purchase Order Event not sent");
        PurchaseOrderEvent poEventData = new ObjectMapper().readValue(receivedPOEvent.records(new TopicPartition(purchaseOrderOutputEventTopic, 0)).get(0).value(), PurchaseOrderEvent.class);
        assertEventData(poEventData);
    }

    private void assertEventData(PurchaseOrderEvent poEvent) {
        //testOutputEventSchema(poEventData);
        assertEquals(msgID, poEvent.getData().getMessageId());
    }

    private void testOutputEventSchema(PurchaseOrderEventData poEventData) {
        final JsonNode eventOutputJson = getJsonNodeFromObject(poEventData);
        PurchaseOrderEventData expectedProductEvent = PurchaseOrderEventDataFactory.createPurchaseOrderForIdAndTimestamp(PURCHASE_ORDER_ID, TIMESTAMP);
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedProductEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));
    }
}
