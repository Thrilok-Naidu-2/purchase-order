package com.marksandspencer.webservice.meta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class WebServiceMetaApplication {

    public static void main(final String[] args) {
        SpringApplication.run(WebServiceMetaApplication.class, args);
    }

}
