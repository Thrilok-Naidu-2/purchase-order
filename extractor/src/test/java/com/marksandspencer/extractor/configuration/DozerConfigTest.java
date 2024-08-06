package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.dozer.DozerBeanMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test class for DozerConfig")
public class DozerConfigTest {

    DozerBeanMapper mapper = new DozerConfig().dozerBeanMapper();

    public DozerConfigTest() throws Exception {
    }

    @Test
    @DisplayName("Test case to verify DozerProcessing is correct and mapping is fine")
    public void testDozerConfigWithValidFields() throws Exception {

        PurchaseOrder purchaseOrder = new PurchaseOrder();
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        Payload payload = purchaseOrderMsg.getPayload();
        mapper.map(purchaseOrderMsg, purchaseOrder);
        assertAll("Testing Purchase Order message to be saved",
                () -> assertEquals(payload.getOrderNumber(), purchaseOrder.getOrderNumber()),
                () -> assertEquals(payload.getMsgType(), purchaseOrder.getMsgType()),
                () -> assertEquals(payload.getBusinessUnit(), purchaseOrder.getBusinessUnit()),
                () -> assertTrue(EqualsBuilder.reflectionEquals(payload.getLineItems(), purchaseOrder.getLineItems())));
    }

    @Test
    @DisplayName("Test case to verify DozerExceptions are thrown")
    public void testDozerConfigWithInvalidFields() throws Exception {

        PurchaseOrder purchaseOrder = new PurchaseOrder();
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createPurchaseOrderMsgWithInvalidDateFormat();
        Payload payload = purchaseOrderMsg.getPayload();
        assertThrows(DateTimeParseException.class,
                () -> mapper.map(purchaseOrderMsg, purchaseOrder));
    }
}

