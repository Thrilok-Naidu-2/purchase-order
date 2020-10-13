package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories(basePackages = {"com.marksandspencer.kafkaeventhub.*"})
@EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
public class ExtractorApplication {

    public static void main(final String[] args) {
        SpringApplication.run(ExtractorApplication.class, args);
    }
}