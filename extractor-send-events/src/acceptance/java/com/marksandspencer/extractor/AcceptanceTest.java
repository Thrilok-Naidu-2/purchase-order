package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEvent;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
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
import io.restassured.module.jsv.JsonSchemaValidator;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "management.health.probes.enabled=true"})
public class AcceptanceTest {

    private static final String msgID = "0000002231217780";

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener poListener;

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

    private static final String EXPECTED_ORDER_NO = "4033565746";

    private static final String OUTPUT_EVENT_SCHEMA = "po-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "po-event-invalid-msg.json";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @BeforeAll
    public static void beforeAll() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() throws Exception {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }


    @Test
    public void shouldSendPOEvent() throws Exception {

        //Consumer<String, String> consumer = configureConsumer();
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(purchaseOrderOutputEventTopic));

        final String POInputEvent = FileUtils.readFile(PO_INPUT_SAMPLE_JSON);
        putMessageOnKafka(topic, POInputEvent);
        poListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPOEvent = consumer.poll(Duration.ofMillis(1000));
            if (receivedPOEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println("Failing the testcase as there are no records polled from consumer");
                    assertEquals(false , receivedPOEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPOEvent.count() > 0) {
                assertEquals(receivedPOEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPOEvent);
                consumer.commitAsync();
                break;
            }
        }
        consumer.close();
    }

    private void putMessageOnKafka(final String topic, final String message) throws InterruptedException {
        Thread.sleep(kafkaTimeout);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private KafkaConsumer<String, String> configureConsumer() {
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put("bootstrap.servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer() );
        consumerProps.put("key.deserializer", StringDeserializer.class);
        consumerProps.put("value.deserializer", StringDeserializer.class);
        consumerProps.put("group.id", "Group-" + UUID.randomUUID());
        consumerProps.put("auto.offset.reset", "earliest");
        consumerProps.put("enable.auto.commit", "true");
        consumerProps.put("serializer.encoding", "UTF8");
        consumerProps.put("max.poll.records", "1000");
        consumerProps.put("key.serializer", StringSerializer.class);
        consumerProps.put("value.serializer", StringSerializer.class);
        return new KafkaConsumer<>(consumerProps);
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPOEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPOEvent.records(new TopicPartition(purchaseOrderOutputEventTopic, 0)).get(0), "Product Event not sent");
        PurchaseOrderEvent poEventData = new ObjectMapper().readValue(receivedPOEvent.records(new TopicPartition(purchaseOrderOutputEventTopic, 0)).get(0).value(), PurchaseOrderEvent.class);
        assertEventData(poEventData);
    }

    private void assertEventData(PurchaseOrderEvent poEventData) {
        testOutputEventSchema(poEventData);
        assertEquals(msgID, poEventData.getData().getMessageId());
        assertNotNull(poEventData.getData());
        assertEquals(EXPECTED_ORDER_NO, poEventData.getData().getOrderNumber());
    }

    private void testOutputEventSchema(PurchaseOrderEvent poEventData) {
        final JsonNode eventOutputJson = getJsonNodeFromObject(poEventData);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), JsonSchemaValidator.matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)
        );

    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);
        assertThat(invalidEventOutputJson.toString(), not(JsonSchemaValidator.matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));
    }
}