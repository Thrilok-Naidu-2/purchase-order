package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderReconHandlerException;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PurchaseOrderReconHandlerTest {

    @Mock
    private PurchaseOrderReconRepository purchaseOrderReconRepository;

    @InjectMocks
    private PurchaseOrderReconHandler purchaseOrderReconHandler;

    @Test
    @DisplayName("Test case to verify process is working as expected")
    public void testProcess() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        PurchaseOrderRecon purchaseOrderRecon = new PurchaseOrderRecon();
        when(purchaseOrderReconRepository.save(any(PurchaseOrderRecon.class))).thenReturn(purchaseOrderRecon);

        purchaseOrderReconHandler.process(purchaseOrderMsg);

        verify(purchaseOrderReconRepository, times(1)).save(any(PurchaseOrderRecon.class));

    }

    @Test
    @DisplayName("Test case to verify process Does not save data for exception")
    public void testProcessWithInvalidData() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        purchaseOrderMsg.getHeader().setCreatedTimestamp(null);

        assertThrows(PurchaseOrderReconHandlerException.class,
                () -> purchaseOrderReconHandler.process(purchaseOrderMsg));
        verify(purchaseOrderReconRepository, times(0)).save(any(PurchaseOrderRecon.class));

    }

}
