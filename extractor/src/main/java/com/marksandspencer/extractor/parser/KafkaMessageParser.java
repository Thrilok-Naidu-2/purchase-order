package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.kafka.I0180Message;
import com.thoughtworks.xstream.XStream;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    @Qualifier("i0180XStream")
    private XStream xStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public I0180Message unmarshal(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            //logger.info("Reading message from Kafka");
            I0180Message i0180Message = unmarshal((String) record.value());
            //logger.info("Message successfully read from Kafka");
            return i0180Message;
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid XML.", e);
            throw e;
        }
    }

    public I0180Message unmarshal(final String xml) {
        return (I0180Message) xStream.fromXML(xml);
    }

}
