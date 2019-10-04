package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.helper.DataReconciliationHelper;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class PurchaseOrderDataIntegrityAcceptanceTest {

    @Autowired
    PurchaseOrderRepository purchaseOrderRepository;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);



    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 23:59:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String idocNumber = "0000001971898249";

    public static final String messageId = "cc79b496cfc211e985f900001a80b5be";

    public static final List<String> IDOCS_LIST_FROM_SAP = Arrays.asList(idocNumber);


    @Before
    public void setup() throws Exception {
        purchaseOrderRepository.save(populatePurchaseOrder());
    }

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        System.setProperty("appender", "logstashConsoleAppender");
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
    }

    @Test
    public void testPriceDataIntegrityResult() {
        List<PurchaseOrder> purchaseOrderResultSetList = purchaseOrderRepository.findByMessageIdIn(IDOCS_LIST_FROM_SAP);
        assertEquals(purchaseOrderResultSetList.get(0).getMessageId(), idocNumber);
    }

    private PurchaseOrder populatePurchaseOrder() {
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        purchaseOrder.setMessageId("0000001971898249");
        return purchaseOrder;
    }







}
