package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

@Service
public class Listener {

    private static final Logger LOGGER = LoggerFactory.getLogger(Listener.class);

    @Value("${kafka.topic}")
    private String topic;

    private KafkaMessageHandler kafkaMessageHandler;

    @Autowired
    public Listener(final KafkaMessageHandler kafkaMessageHandler) {
        this.kafkaMessageHandler = kafkaMessageHandler;
    }

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void consume(final ConsumerRecord<?, ?> consumerRecord, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(consumerRecord.offset()));
            LOGGER.info("STARTED: Reading message from Kafka for topic: {}", topic);
            kafkaMessageHandler.process(consumerRecord);
        } catch (final Exception e) {
            LOGGER.error("Kafka Message could not be processed: ", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }
}
