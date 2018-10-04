package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.persistence.kafka.I0180Message;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public void process(final ConsumerRecord<?, ?> record) {
		try {
			I0180Message i0180Message = kafkaMessageParser.unmarshal(record);
			process(i0180Message);
		} catch (Exception e) {
			logger.error("Processing message failed.", e);
		} finally {
			MDC.clear();
		}
	}

	private void process(final I0180Message message) {
		logWithMessageId(message);
		logWithIDocNum(message);
		logger.info("Processing message.");

		if (shouldProcessMessage(message)) {
			logger.info("Message Processing Started");
			//Logic for processing here
		} else {
			logger.info("Message not most recent Ignoring");
		}
	}

	private void logWithMessageId(final I0180Message i0180Message) {
		if (i0180Message != null && i0180Message.getHeader() != null) {
			String messageId = i0180Message.getHeader().getMessageId();
			MDC.put("messageId", messageId);
		} else {
			logger.warn("No Message ID found for message");
		}
	}

	private void logWithIDocNum(final I0180Message i0180Message) {
		if (i0180Message != null && i0180Message.getHeader() != null && i0180Message.getHeader().getIntegrationExtension() != null) {
			String iDocNum = i0180Message.getHeader().getIntegrationExtension().getiDocNum();
			MDC.put("sourceTransactionId", iDocNum);
		} else {
			logger.warn("No IDocNum found for message");
		}
	}

	/**
	 * We will only want to process a message if we are going to change the database.
	 * This means only if there is no PO in the db already, or if the new article has a later timestamp than the one in the db, will we update.
	 *
	 * @param message
	 * 		the xml message.
	 * @return true if will edit database
	 */

	private boolean shouldProcessMessage(final I0180Message message) {
		// Say all products are in the db. We only process message if db date is older or same as new date.
		return true;
	}


}
