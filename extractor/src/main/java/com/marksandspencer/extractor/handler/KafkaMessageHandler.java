package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class KafkaMessageHandler {

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private PurchaseOrderHandler purchaseOrderHandler;


	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public void process(final ConsumerRecord<?, ?> record) {
		try {
			PurchaseOrderMsg purchaseOrderMsg = kafkaMessageParser.unmarshal(record);
			process(purchaseOrderMsg);
		} catch (Exception e) {
			logger.error("Processing message failed.", e);
		} finally {
			MDC.clear();
		}
	}

	private void process(final PurchaseOrderMsg purchaseOrderMsg) throws IOException {
		logWithMessageId(purchaseOrderMsg);
		logger.info("Processing message.");

		if (shouldProcessMessage(purchaseOrderMsg)) {
			logger.info("Message Processing Started");
			//Logic for processing here
			purchaseOrderHandler.processMessage(purchaseOrderMsg);
		} else {
			logger.info("Message not most recent Ignoring");
		}
	}

	private void logWithMessageId(final PurchaseOrderMsg purchaseOrderMsg) {
		if (purchaseOrderMsg != null && purchaseOrderMsg.getHeader() != null) {
			String messageId = purchaseOrderMsg.getHeader().getMessageId();
			MDC.put("messageId", messageId);
		} else {
			logger.warn("No Message ID found for message");
		}
	}
	/**
	 * We will only want to process a message if we are going to change the database.
	 * This means only if there is no PO in the db already, or if the new article has a later timestamp than the one in the db, will we update.
	 *
	 * @param purchaseOrderMsg
	 * 		the xml message.
	 * @return true if will edit database
	 */

	private boolean shouldProcessMessage(final PurchaseOrderMsg purchaseOrderMsg) {
		// Say all products are in the db. We only process message if db date is older or same as new date.
		return true;
	}


}
