package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor", "com.marksandspencer.kafkaeventhub" })
public class ApplicationConfig {

    @Value("${spring.data.mongodb.kafkaEventHistoryCollectionName}")
    private String kafkaEventHistoryCollectionName;

    public String getKafkaEventHistoryCollectionName() {
        return kafkaEventHistoryCollectionName;
    }

    public void setKafkaEventHistoryCollectionName(String kafkaEventHistoryCollectionName) {
        this.kafkaEventHistoryCollectionName = kafkaEventHistoryCollectionName;
    }

}
