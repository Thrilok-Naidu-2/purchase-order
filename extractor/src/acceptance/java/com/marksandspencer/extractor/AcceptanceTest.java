package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class AcceptanceTest {

    @Autowired
    private Listener listener;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${spring.kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<PurchaseOrder, String> template;


    private static final String PO_SAMPLE_XML = "sample-I0180.xml";


    @BeforeClass
    public static void setUpBeforeClass() {
        System.setProperty("spring.kafka.bootstrap-servers", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<PurchaseOrder, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Before
    public void setUp() throws Exception {
     //setup here
    }

    @After
    public void tearDown() {

    }

    @Test
    public void shouldUpdateCustomerPreferenceRecord() throws InterruptedException {
        addMessageToKafkaFromFile(PO_SAMPLE_XML);
        //assert here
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
