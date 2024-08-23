package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.handler.event.PurchaseOrderEventHandler;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    KafkaMessageParser kafkaMessageParser;

    PurchaseOrderEventHandler purchaseOrderEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, final PurchaseOrderEventHandler purchaseOrderEventHandler) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.purchaseOrderEventHandler = purchaseOrderEventHandler;
    }

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            PurchaseOrderMsg purchaseOrderMsg = kafkaMessageParser.unmarshal(consumerRecord);
            process(purchaseOrderMsg);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final PurchaseOrderMsg purchaseOrderMsg) {
        logWithMessageIdAndOrderNumber(purchaseOrderMsg);
        logger.info("Generating PO event message.");
        purchaseOrderEventHandler.process(purchaseOrderMsg);

    }

    private void logWithMessageIdAndOrderNumber(final PurchaseOrderMsg purchaseOrderMsg) {
        if (purchaseOrderMsg != null && purchaseOrderMsg.getHeader() != null) {
            String messageId = purchaseOrderMsg.getHeader().getMessageId();
            MDC.put("messageId", messageId);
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
}
