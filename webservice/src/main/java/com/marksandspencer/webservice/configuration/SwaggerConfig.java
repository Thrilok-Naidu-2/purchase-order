package com.marksandspencer.webservice.configuration;

import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.servlet.config.annotation.EnableWebMvc;
//
//
//import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    @Value("${uuid.key:x-transaction-id}")
    private String appUuidKey;

    /**
     * Build an api to use for Swagger documentation.
     *
     * @return api path built for swagger.
     */

    @Bean
    public GlobalOpenApiCustomizer consumerTypeHeaderOpenAPICustomiser() {
        return openApi -> openApi.getPaths().values().stream().flatMap(pathItem -> pathItem.readOperations().stream())
                .forEach(operation -> operation.addParametersItem(new HeaderParameter().name(appUuidKey).description("Transaction Id").required(false)));
    }
}
