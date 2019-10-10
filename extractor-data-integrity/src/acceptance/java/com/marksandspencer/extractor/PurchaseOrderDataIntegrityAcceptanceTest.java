package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.helper.DataReconciliationHelper;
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

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
public class PurchaseOrderDataIntegrityAcceptanceTest {

    @Autowired
    PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;


    @Value("${kafka.topic}")
    private String topic;

    private static KafkaTemplate<PurchaseOrder, String> template;


    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 23:59:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String idocNumber = "0000001971898249";

    public static final String messageId = "cc79b496cfc211e985f900001a80b5be";

    public static final List<String> IDOCS_LIST_FROM_SAP = Arrays.asList(idocNumber);


    private KafkaTemplate<PurchaseOrder, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<PurchaseOrder, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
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
        purchaseOrderRepository.save(populatePurchaseOrder());
    }

    @AfterEach
    public void tearDown() {
        purchaseOrderRepository.deleteAll();
    }

    @Test
    public void testPurchaseOrderDataIntegrityResult() {
        List<PurchaseOrder> purchaseOrderResultSetList = purchaseOrderRepository.findByMessageIdIn(IDOCS_LIST_FROM_SAP);
        assertEquals(purchaseOrderResultSetList.get(0).getMessageId(), idocNumber);
    }

    private PurchaseOrder populatePurchaseOrder() {
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        purchaseOrder.setMessageId("0000001971898249");
        return purchaseOrder;
    }







}
