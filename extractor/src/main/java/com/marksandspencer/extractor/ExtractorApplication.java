package com.marksandspencer.extractor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.context.ApplicationContext;

import java.util.Arrays;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories
@EnableAutoConfiguration
public class ExtractorApplication implements CommandLineRunner {

    @Autowired
    private ApplicationContext appContext;

    public static void main(final String[] args) {
        SpringApplication.run(ExtractorApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        String[] beans = appContext.getBeanDefinitionNames();
        Arrays.sort(beans);
//        for (String bean : beans) {
//            System.out.println(bean);
//        }
    }
}