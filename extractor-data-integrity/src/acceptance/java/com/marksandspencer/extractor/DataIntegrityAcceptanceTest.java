package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.helper.DataReconciliationHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class DataIntegrityAcceptanceTest extends AcceptanceTest {

    @Autowired
    PurchaseOrderReconRepository purchaseOrderReconRepository;

    private static final String FILE_NAME_PURCHASE_ORDER_MANIFEST = "sample-I0180.xml";

    private static final String DATA_INTEGRITY_ID = "ORDERS05_ORDERS_0000001972123330";

    public static final Instant lastUpdatedSource = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");


    @Autowired
    DataIntegrityRepository dataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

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

    @Test
    public void testDataIntegrityScheduler() {
        dataIntegrityRepository.save(createDataIntegrityResultForScheduler());

        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<DataIntegrityResult> dataIntegrityResultsList = dataIntegrityRepository.findByLastUpdatedSourceLessThan(purgeLimit);
        assertEquals(1, dataIntegrityResultsList.size());
    }

    private static DataIntegrityResult createDataIntegrityResultForScheduler() {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setLastUpdatedSource(lastUpdatedSource);
        return dataIntegrityResult;
    }

}
