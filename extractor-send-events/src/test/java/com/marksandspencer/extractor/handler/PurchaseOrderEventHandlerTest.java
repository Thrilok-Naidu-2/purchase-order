package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.PurchaseOrderCloudEventType;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.handler.event.PurchaseOrderEventHandler;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.dozer.DozerBeanMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;

import static com.marksandspencer.extractor.domain.event.PurchaseOrderCloudEventType.PURCHASE_ORDER_EVENT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class PurchaseOrderEventHandlerTest {

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/purchase-order.schema.json");

    @Mock
    private DozerBeanMapper dozerBeanMapper;

    @InjectMocks
    private PurchaseOrderEventHandler purchaseOrderEventHandler;

    private static final String URI_PART_FOR_CLOUD_EVENT_SOURCE = "/api/purchaseorder/v1";

    private final URI cloudEventSourceUri = URI.create(URI_PART_FOR_CLOUD_EVENT_SOURCE);

    private static final String URI_PART_FOR_CLOUD_EVENT_SUBJECT = URI_PART_FOR_CLOUD_EVENT_SOURCE + "/details/ordernumber";

    @Test
    @DisplayName("Test case to verify purchaseOrderEventHandler.buildCloudEvent is working as expected")
    public void testBuildCloudEvent() throws Exception {
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        CloudEvent cloudEvent = purchaseOrderEventHandler.buildCloudEvent(purchaseOrderMsg, PurchaseOrderCloudEventType.getEventForEventName("purchaseorder"));
        assertNotNull(cloudEvent.getCloudEventId());
        assertEquals(cloudEventSourceUri, cloudEvent.getSource());
        assertEquals(PURCHASE_ORDER_EVENT.getType(), cloudEvent.getType());
        assertEquals(URI_PART_FOR_CLOUD_EVENT_SUBJECT, cloudEvent.getSubject());
        assertNotNull(cloudEvent.getData());
    }

}
