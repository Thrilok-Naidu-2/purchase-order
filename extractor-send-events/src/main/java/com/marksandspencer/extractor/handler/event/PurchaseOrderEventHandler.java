package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.PurchaseOrderCloudEventType;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderEventHandlerException;
import com.marksandspencer.kafkaeventhub.domain.enums.CloudEventSpecVersion;
import com.marksandspencer.kafkaeventhub.domain.enums.DataContentType;
import com.marksandspencer.kafkaeventhub.domain.event.CloudEvent;
import com.marksandspencer.kafkaeventhub.service.KafkaCloudEventService;
import org.dozer.DozerBeanMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class PurchaseOrderEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String URI_PART_FOR_CLOUD_EVENT_SOURCE = "/api/purchaseorder/v1";

    private static final String URI_PART_FOR_CLOUD_EVENT_SUBJECT = URI_PART_FOR_CLOUD_EVENT_SOURCE + "/details/ordernumber";

    private static final String I2726_EVENT_NAME = "purchaseorder";

    private final URI cloudEventSourceUri = URI.create(URI_PART_FOR_CLOUD_EVENT_SOURCE);

    @Value("${kafkaeventhub.sendPurchaseOrderEvents}")
    private boolean sendPurchaseOrderEvents;

    @Value("${kafkaeventhub.kafka.topic}")
    private String eventTopic;

    private final KafkaCloudEventService kafkaCloudEventService;

    private final DozerBeanMapper dozerBeanMapper;

    public PurchaseOrderEventHandler(@Autowired KafkaCloudEventService kafkaCloudEventService,
                                     @Autowired DozerBeanMapper dozerBeanMapper) {
        this.kafkaCloudEventService = kafkaCloudEventService;
        this.dozerBeanMapper = dozerBeanMapper;
    }

    public void process(final PurchaseOrderMsg purchaseOrderMsg) {
        try {
            if (sendPurchaseOrderEvents) {
                CloudEvent cloudEvent = buildCloudEvent(purchaseOrderMsg, PurchaseOrderCloudEventType.getEventForEventName(I2726_EVENT_NAME));
                this.kafkaCloudEventService.emitCloudEvent(cloudEvent, eventTopic, false);
                logger.info("Emitted purchase order event with id {}", cloudEvent.getCloudEventId());
            }
        } catch (Exception e) {
            throw new PurchaseOrderEventHandlerException("Purchase Order Event generation unsuccessful.", e);
        }
    }

    public CloudEvent buildCloudEvent(PurchaseOrderMsg purchaseOrderMsg, PurchaseOrderCloudEventType cloudEventType) {
        CloudEvent cloudEvent = new CloudEvent(CloudEventSpecVersion.VERSION_1,
                UUID.randomUUID().toString(), cloudEventSourceUri, cloudEventType.getType());
        cloudEvent.setSubject(URI_PART_FOR_CLOUD_EVENT_SUBJECT);
        cloudEvent.setTime(OffsetDateTime.now());
        cloudEvent.setDataContentType(DataContentType.APPLICATION_JSON_TYPE);
        PurchaseOrderEventData purchaseOrderEventData = new PurchaseOrderEventData();
        generatePurchaseOrderEventData(purchaseOrderMsg, purchaseOrderEventData);
        cloudEvent.setData(purchaseOrderEventData);
        return cloudEvent;
    }

    private PurchaseOrderEventData generatePurchaseOrderEventData(PurchaseOrderMsg purchaseOrderMsg, PurchaseOrderEventData purchaseOrderEventData) {
        logger.info("Dozer: Parsing POJO to Event Data Object");
        dozerBeanMapper.map(purchaseOrderMsg, purchaseOrderEventData);
        logger.info("Dozer: Parsing Successful");
        return purchaseOrderEventData;
    }
}