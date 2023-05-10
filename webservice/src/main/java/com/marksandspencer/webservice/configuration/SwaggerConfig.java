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
//    @Bean
//    public Docket api() {
//        Parameter applicationName = new ParameterBuilder()
//				.name("applicationName")
//                .description("Application Name")
//                .modelRef(new ModelRef("string"))
//                .parameterType("query")
//                .required(true)
//                .build();
//        Parameter appUuidKeyParameter = new ParameterBuilder()
//				.name(appUuidKey)
//				.modelRef(new ModelRef("string"))
//				.description("Transaction Id")
//				.parameterType("header")
//				.required(false)
//				.build();
//        return new Docket(DocumentationType.SWAGGER_2).globalOperationParameters(Arrays.asList(applicationName, appUuidKeyParameter))
//                .select()
//                .apis(RequestHandlerSelectors.withClassAnnotation(RestController.class))
//                .paths(PathSelectors.any())
//                .build();
//    }
    @Bean
    public GlobalOpenApiCustomizer consumerTypeHeaderOpenAPICustomiser() {
        return openApi -> openApi.getPaths().values().stream().flatMap(pathItem -> pathItem.readOperations().stream())
                .forEach(operation -> operation.addParametersItem(new HeaderParameter().name(appUuidKey).description("Transaction Id").required(false)));
    }
}
