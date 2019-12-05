package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("test")
public class DataIntegrityAcceptanceTest extends AcceptanceTest {

    @Autowired
    PurchaseOrderReconRepository purchaseOrderReconRepository;

    private static final String FILE_NAME_PURCHASE_ORDER_MANIFEST = "sample-I0180.xml";

    private static final String DATA_INTEGRITY_ID = "ORDERS05_0000001972123330";

    @AfterEach
    public void tearDown() {
        purchaseOrderReconRepository.deleteAll();
        dataIntegrityRepository.deleteAll();
    }

    @Test
    public void testPurchaseOrderDataIntegrityResultShouldShowZeroGap() throws InterruptedException {
        List<PurchaseOrderRecon> reconList = PurchaseOrderReconReconFactory.getReconList();
        purchaseOrderReconRepository.saveAll(reconList);

        addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);

        DataIntegrityResult dataIntegrityResult = dataIntegrityRepository.findBySourceTransactionId(DATA_INTEGRITY_ID);
        Assertions.assertEquals(3, dataIntegrityResult.getiDocCountInMongo());
        Assertions.assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        Assertions.assertEquals(3, dataIntegrityResult.getPurchaseOrderListInSap().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingIdocsInES().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingCnHPOsInES().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingOtherPOsInES().size());

    }

    @Test
    public void testPurchaseOrderDataIntegrityResultShouldShowOneGap() throws InterruptedException {
        List<PurchaseOrderRecon> reconList = PurchaseOrderReconReconFactory.getReconList();
        reconList.remove(reconList.size() - 1);
        purchaseOrderReconRepository.saveAll(reconList);

        addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);

        DataIntegrityResult dataIntegrityResult = dataIntegrityRepository.findBySourceTransactionId(DATA_INTEGRITY_ID);
        Assertions.assertEquals(2, dataIntegrityResult.getiDocCountInMongo());
        Assertions.assertEquals(3, dataIntegrityResult.getiDocCountInSap());
        Assertions.assertEquals(3, dataIntegrityResult.getPurchaseOrderListInSap().size());
        Assertions.assertEquals(1, dataIntegrityResult.getMissingIdocsInES().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingCnHPOsInES().size());
        Assertions.assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size());
        Assertions.assertEquals(1, dataIntegrityResult.getMissingOtherPOsInES().size());
        Assertions.assertTrue(dataIntegrityResult.getPurchaseOrderListInSap().contains(dataIntegrityResult.getMissingOtherPOsInES().get(0)));

    }


}
