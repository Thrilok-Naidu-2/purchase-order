package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.extractor.util.PoReconFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class PurchaseOrderDataIntegrityProcessorTest {

    private final PurchaseOrderReconRepository purchaseOrderReconRepository = mock(PurchaseOrderReconRepository.class);

    DataIntegrityProcessor purchaseOrderDataIntegrityProcessor = new PurchaseOrderDataIntegrityProcessor(purchaseOrderReconRepository);

    public static I0882Message purchaseorderMessage;

    public static I0882Message.MdInterface mdInterface;

    @BeforeAll
    public static void getMessage() {

        purchaseorderMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0180();
        mdInterface = I0882MessageCreator.getMdInterface(purchaseorderMessage, 0);

    }


    @Test
    public void testGetDataIntegrityResult() throws Exception {
        DataIntegrityResult dataIntegrityResult = purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(mdInterface);
        assertEquals(0, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        assertEquals(3, dataIntegrityResult.getMissingIdocsInES().size());
    }

    @Test
    public void testGetDataIntegrityResultZeroGap() throws Exception {
        List<PurchaseOrderRecon> reconList = PoReconFactory.getReconList(mdInterface);
        when(purchaseOrderReconRepository.findByMessageIdIn(anyList())).thenReturn(reconList);

        DataIntegrityResult dataIntegrityResult = purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(mdInterface);

        assertEquals(3, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        assertEquals(3, dataIntegrityResult.getPurchaseOrderListInSap().size());
        assertEquals(0, dataIntegrityResult.getMissingIdocsInES().size());
        assertEquals(0, dataIntegrityResult.getMissingCnHPOsInES().size());
        assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size());
        assertEquals(0, dataIntegrityResult.getMissingOtherPOsInES().size());

    }

    @Test
    public void testGetDataIntegrityResultShouldShowOneGap() {
        List<PurchaseOrderRecon> reconList = PoReconFactory.getReconList(mdInterface);
        reconList.remove(reconList.size() - 1);
        when(purchaseOrderReconRepository.findByMessageIdIn(anyList())).thenReturn(reconList);

        DataIntegrityResult dataIntegrityResult = purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(mdInterface);

        assertEquals(2, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        assertEquals(3, dataIntegrityResult.getPurchaseOrderListInSap().size());
        assertEquals(1, dataIntegrityResult.getMissingIdocsInES().size());
        assertEquals(0, dataIntegrityResult.getMissingCnHPOsInES().size());
        assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size());
        assertEquals(1, dataIntegrityResult.getMissingOtherPOsInES().size());
        assertTrue(dataIntegrityResult.getPurchaseOrderListInSap().contains(dataIntegrityResult.getMissingOtherPOsInES().get(0)));
    }

}
