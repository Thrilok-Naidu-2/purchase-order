package com.marksandspencer.extractor.handler;

import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderHandlerException;
import com.marksandspencer.extractor.factory.PurchaseOrderFactory;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import com.marksandspencer.extractor.util.ReportResponseGenerator;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.dozer.DozerBeanMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PurchaseOrderHandlerTest {

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/purchase-order.schema.json");

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private PurchaseOrderReconRepository purchaseOrderReconRepository;

    @Mock
    private DozerBeanMapper dozerBeanMapper;

    @InjectMocks
    private PurchaseOrderHandler purchaseOrderHandler;

    private static final String ORDER_NUMBER = "0000000011600593";

    private static final String TIMESTAMP = "2018-12-17T00:32:07";

    private static final String INSTANT_TIMESTAMP = "2018-12-17T00:32:07Z";

    @Test
    @DisplayName("Test case to verify purchaseOrderHandler.processMessage is working as expected")
    public void testProcessMessage() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        PurchaseOrderRecon purchaseOrderRecon = new PurchaseOrderRecon();
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(purchaseOrder);
        when(purchaseOrderReconRepository.save(any(PurchaseOrderRecon.class))).thenReturn(purchaseOrderRecon);
        purchaseOrderHandler.processMessage(purchaseOrderMsg);
        verify(purchaseOrderRepository, times(1)).save(any(PurchaseOrder.class));
        verify(purchaseOrderReconRepository, times(1)).save(any(PurchaseOrderRecon.class));

    }

    @Test
    @DisplayName("Test case to verify purchaseOrderHandler.processMessage Does not save data for exception")
    public void testProcessMessageWithInvalidJson() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        when(dozerBeanMapper.map(Payload.class, PurchaseOrder.class)).thenThrow(new PurchaseOrderHandlerException("Exception while Dozer Mapping"));
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(purchaseOrder);
        assertThrows(PurchaseOrderHandlerException.class,
                () -> purchaseOrderHandler.processMessage(purchaseOrderMsg));
        verify(purchaseOrderRepository, times(0)).save(any(PurchaseOrder.class));

    }

    @Test
    @DisplayName("Test case to verify purchaseOrderHandler.processMessage Does not save data for exception")
    public void testProcessMessageWithSaveFailed() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        PurchaseOrder purchaseOrder = new PurchaseOrder();
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenThrow(new PurchaseOrderHandlerException("Exception while Saving data"));
        assertThrows(PurchaseOrderHandlerException.class,
                () -> purchaseOrderHandler.processMessage(purchaseOrderMsg));
        verify(purchaseOrderRepository, times(1)).save(any(PurchaseOrder.class));

    }

    @Test
    @DisplayName("Test case to verify PurchaseOrder POJO is valid with the Schema")
    public void testGeneratePurchaseOrder() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        PurchaseOrder purchaseOrder = PurchaseOrderFactory.createPurchaseOrderForIdAndTimestamp(ORDER_NUMBER, TIMESTAMP);
        final PurchaseOrder expectedPurchaseOrder = purchaseOrderHandler.generatePurchaseOrder(purchaseOrderMsg, purchaseOrder);
        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(expectedPurchaseOrder);
        System.out.println(result);
        assertAll("Testing Purchase Order Header Properties to be set",
                () -> assertEquals(INSTANT_TIMESTAMP, expectedPurchaseOrder.getCreatedTimestamp().toString()),
                () -> assertEquals(purchaseOrderMsg.getHeader().getMessageId(), expectedPurchaseOrder.getMessageId()),
                () -> assertEquals(purchaseOrderMsg.getHeader().getCorrelationId(), expectedPurchaseOrder.getCorrelationId()),
                () -> assertTrue(result.isSuccess(), ReportResponseGenerator.getReportResponse(result)));
    }

}
