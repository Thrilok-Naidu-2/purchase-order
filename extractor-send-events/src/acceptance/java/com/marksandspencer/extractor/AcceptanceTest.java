package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.DozerConfig;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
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

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<PurchaseOrderMsg, String> template;

    private static final String PURCHASE_ORDER_ID = "4033565746";

    private PurchaseOrderEventData expectedPurchaseOrderEventData;

    private static final String PO_SAMPLE_JSON = "purchase-order-msg.json";


    private static final String TIMESTAMP = "2018-12-17T00:32:07Z";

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
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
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
        template.send(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }
}
