package com.marksandspencer.extractor;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEvent;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.utils.files.FileUtils;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1)
@ActiveProfiles("integrationTest")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
public class POIntegrationTest {

    private static final String PO_INPUT_SAMPLE_JSON = "purchase-order-msg.json";

    private static final String OUTPUT_EVENT_SCHEMA = "po-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "po-event-invalid-msg.json";

    @Value("${kafka.topic}")
    private String sourceTopic;

    @Value("${kafkaeventhub.kafka.topic}")
    private String destinationTopic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Autowired
    Listener listener;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String MESSAGE_ID = "0000002231217780";

    private static final String EXPECTED_ORDER_NO = "4033565746";

    private  KafkaTemplate<String, String> template;

    private KafkaTemplate<String, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeEach
    public void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(sourceTopic);
    }


    @Test
    public void shouldSendPOEvent() throws InterruptedException, JsonProcessingException {

        Consumer<String, String> consumer = configureConsumer();
        consumer.subscribe(Collections.singletonList(destinationTopic));

        final String POInputEvent = FileUtils.readFile(PO_INPUT_SAMPLE_JSON);
        putMessageOnKafka(POInputEvent);
        Thread.sleep(1000);
        final ConsumerRecords<String, String> receivedPOEvent = consumer.poll(Duration.ofMillis(1000));

        assertEquals(false, receivedPOEvent.isEmpty());

        if (!receivedPOEvent.isEmpty()) {
            PurchaseOrderEvent poEventData = new ObjectMapper().readValue(receivedPOEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), PurchaseOrderEvent.class);
            assertEventData(poEventData);
        }

    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(sourceTopic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }


    private KafkaConsumer<String, String> configureConsumer() {
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put("bootstrap.servers", bootstrapServer );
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

    private void assertEventData(PurchaseOrderEvent poEventData) {
        testOutputEventSchema(poEventData);
        assertEquals(MESSAGE_ID, poEventData.getData().getMessageId());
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
