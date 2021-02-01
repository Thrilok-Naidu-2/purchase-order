package com.marksandspencer.extractor;

import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class DataIntegrityAcceptanceTest extends AcceptanceTest {

    @Autowired
    PurchaseOrderReconRepository purchaseOrderReconRepository;

    private static final String FILE_NAME_PURCHASE_ORDER_MANIFEST = "sample-I0180.xml";

    private static final String DATA_INTEGRITY_ID = "ORDERS05_ORDERS_0000001972123330";

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @AfterEach
    public void tearDown() {
        purchaseOrderReconRepository.deleteAll();
        dataIntegrityRepository.deleteAll();
    }

    @Test
    public void testPurchaseOrderDataIntegrityResultShouldShowOneGap() throws InterruptedException {
        List<PurchaseOrderRecon> reconList = PurchaseOrderReconReconFactory.getReconList();
        purchaseOrderReconRepository.saveAll(reconList);

        addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);

        DataIntegrityResult dataIntegrityResult = dataIntegrityRepository.findBySourceTransactionId(DATA_INTEGRITY_ID);
        assertAll("Testing Purchase Order integrity message for one cnh PO",
                () -> assertEquals(3, dataIntegrityResult.getiDocCountInMongo()),
                () -> assertEquals(4, dataIntegrityResult.getiDocCountInSap()),
                () -> assertEquals(4, dataIntegrityResult.getPurchaseOrderListInSap().size()),
                () -> assertEquals(1, dataIntegrityResult.getMissingIdocsInES().size()),
                () -> assertEquals(1, dataIntegrityResult.getMissingCnHPOsInES().size()),
                () -> assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size()),
                () -> assertEquals(0, dataIntegrityResult.getMissingOtherPOsInES().size())
        );

    }

    @Test
    public void testPurchaseOrderDataIntegrityResultShouldShowTwoGap() throws InterruptedException {
        List<PurchaseOrderRecon> reconList = PurchaseOrderReconReconFactory.getReconList();
        reconList.remove(reconList.size() - 1);
        purchaseOrderReconRepository.saveAll(reconList);

        addMessageToKafkaFromFile(FILE_NAME_PURCHASE_ORDER_MANIFEST);

        DataIntegrityResult dataIntegrityResult = dataIntegrityRepository.findBySourceTransactionId(DATA_INTEGRITY_ID);
        assertAll("Testing Purchase Order integrity message for two cnh PO's ",
                () -> assertEquals(2, dataIntegrityResult.getiDocCountInMongo()),
                () -> assertEquals(4, dataIntegrityResult.getiDocCountInSap()),
                () -> assertEquals(4, dataIntegrityResult.getPurchaseOrderListInSap().size()),
                () -> assertEquals(2, dataIntegrityResult.getMissingIdocsInES().size()),
                () -> assertEquals(1, dataIntegrityResult.getMissingCnHPOsInES().size()),
                () -> assertEquals(0, dataIntegrityResult.getMissingFoodPOsInES().size()),
                () -> assertEquals(1, dataIntegrityResult.getMissingOtherPOsInES().size()),
                () -> assertTrue(dataIntegrityResult.getPurchaseOrderListInSap().contains(dataIntegrityResult.getMissingOtherPOsInES().get(0)))
        );

    }


}
