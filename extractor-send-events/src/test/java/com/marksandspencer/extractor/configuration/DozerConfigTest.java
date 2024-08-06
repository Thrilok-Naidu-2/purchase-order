package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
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

        PurchaseOrderEventData purchaseOrderEventData = new PurchaseOrderEventData();
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        Payload payload = purchaseOrderMsg.getPayload();
        mapper.map(purchaseOrderMsg, purchaseOrderEventData);
        assertAll("Testing Purchase Order event message to be sent",
                () -> assertEquals(payload.getOrderNumber(), purchaseOrderEventData.getOrderNumber()),
                () -> assertEquals(payload.getMsgType(), purchaseOrderEventData.getMsgType()),
                () -> assertEquals(payload.getBusinessUnit(), purchaseOrderEventData.getBusinessUnit()),
                () -> assertTrue(EqualsBuilder.reflectionEquals(payload.getLineItems(), purchaseOrderEventData.getLineItems())));
    }

    @Test
    @DisplayName("Test case to verify DozerExceptions are thrown")
    public void testDozerConfigWithInvalidFields() throws Exception {

        PurchaseOrderEventData purchaseOrderEventData = new PurchaseOrderEventData();
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createPurchaseOrderMsgWithInvalidDateFormat();
        Payload payload = purchaseOrderMsg.getPayload();
        assertThrows(DateTimeParseException.class,
                () -> mapper.map(purchaseOrderMsg, purchaseOrderEventData));
    }
}

