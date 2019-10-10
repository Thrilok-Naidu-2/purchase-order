package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
public class PurchaseOrderDataIntegrityProcessorTest {

    private final PurchaseOrderRepository purchaseOrderRepository = mock(PurchaseOrderRepository.class);

    DataIntegrityProcessor purchaseOrderDataIntegrityProcessor = new PurchaseOrderDataIntegrityProcessor(purchaseOrderRepository);

    public static I0882Message purchaseorderMessage;

    public static I0882Message.MdInterface mdInterface;

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:27:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    @BeforeAll
    public static void getMessage() {

        purchaseorderMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0180();
        mdInterface = I0882MessageCreator.getMdInterface(purchaseorderMessage, 0);

    }


    @Test
    public void testGetDataIntegrityResult() throws Exception {

        DataIntegrityResult dataIntegrityResult = purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
        assertEquals(0, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        assertEquals(3, dataIntegrityResult.getMissingIdocsInEs().size());
    }

}
