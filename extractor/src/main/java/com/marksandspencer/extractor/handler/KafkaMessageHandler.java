package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.utils.datetime.InstantUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    KafkaMessageParser kafkaMessageParser;

    PurchaseOrderHandler purchaseOrderHandler;

    PurchaseOrderReconHandler purchaseOrderReconHandler;

    PurchaseOrderRepository purchaseOrderRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, final PurchaseOrderHandler purchaseOrderHandler, final PurchaseOrderReconHandler purchaseOrderReconHandler, final PurchaseOrderRepository purchaseOrderRepository) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.purchaseOrderHandler = purchaseOrderHandler;
        this.purchaseOrderReconHandler = purchaseOrderReconHandler;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            PurchaseOrderMsg purchaseOrderMsg = kafkaMessageParser.unmarshal(consumerRecord);
            purchaseOrderReconHandler.process(purchaseOrderMsg);
            process(purchaseOrderMsg);
        } catch (Exception e) {
            logger.warn("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final PurchaseOrderMsg purchaseOrderMsg) {
        logWithMessageIdAndOrderNumber(purchaseOrderMsg);
        logger.debug("Processing message.");

        if (shouldProcessMessage(purchaseOrderMsg)) {
            logger.debug("Message Processing Started");
            //Logic for processing here
            purchaseOrderHandler.processMessage(purchaseOrderMsg);
        } else {
            logger.info("Message not most recent Ignoring");
        }
    }

    private void logWithMessageIdAndOrderNumber(final PurchaseOrderMsg purchaseOrderMsg) {
        if (purchaseOrderMsg != null && purchaseOrderMsg.getHeader() != null) {
            String messageId = purchaseOrderMsg.getHeader().getMessageId();
            MDC.put("sapMessageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
        if (purchaseOrderMsg != null && purchaseOrderMsg.getPayload() != null) {
            String orderNumber = purchaseOrderMsg.getPayload().getOrderNumber();
            MDC.put("orderNumber", orderNumber);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    /**
     * We will only want to process a message if we are going to change the database.
     * This means only if there is no PO in the db already, or if the new article has a later timestamp than the one in the db, will we update.
     *
     * @param purchaseOrderMsg
     *         the xml message.
     * @return true if will edit database
     */
    private boolean shouldProcessMessage(final PurchaseOrderMsg purchaseOrderMsg) {
        // Say all po's are in the db. We only process message if db date is older or same as new date.
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByOrderNumber(purchaseOrderMsg.getPayload().getOrderNumber());
        return null == purchaseOrder || !purchaseOrderIsOlderOrSame(purchaseOrder, purchaseOrderMsg);
    }

    private boolean purchaseOrderIsOlderOrSame(final PurchaseOrder purchaseOrder, final PurchaseOrderMsg message) {
        // if message later than PO, result will be greater than 0
        return purchaseOrder.getCreatedTimestamp().isAfter(InstantUtils.fromIsoDateTime(message.getHeader().getCreatedTimestamp())) && Long.parseLong(purchaseOrder.getMessageId()) >= Long.parseLong(message.getHeader().getMessageId());
    }

}
