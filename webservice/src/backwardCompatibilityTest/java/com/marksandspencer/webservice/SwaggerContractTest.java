package com.marksandspencer.webservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.utils.backwardcompatibility.model.SwaggerDifference;
import com.marksandspencer.webservice.configuration.PurchaseOrderConfig;
import com.marksandspencer.webservice.configuration.UserConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static com.marksandspencer.utils.backwardcompatibility.compare.ContractDiffUtil.compareResults;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
@TestPropertySource(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration")
public class SwaggerContractTest {

    static final String SWAGGER_V2_APIDOCS_PATH = "/v2/api-docs";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private PurchaseOrderConfig purchaseOrderConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    private JsonNode oldSpec;

    private JsonNode newSpec;

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = purchaseOrderConfig.getEndpoint() + ":" + port;

        newSpec = given().config(relaxedValidationConfig).get(path + SWAGGER_V2_APIDOCS_PATH).body().as(JsonNode.class);
        oldSpec = given().config(relaxedValidationConfig).get(primaryHost + SWAGGER_V2_APIDOCS_PATH).body().as(JsonNode.class);
    }

    @Test
    void testSwaggerDocsBackwardCompatibility() {
        final SwaggerDifference swaggerDifference = compareResults(oldSpec, newSpec);
        assertAll(
                () -> assertThat("Deleted paths:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeletePathList())),
                () -> assertThat("Edited parameters to required:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditParamRequiredList())),
                () -> assertThat("Deleted parameters:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeleteParamList())),
                () -> assertThat("Added required parameters:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getAddRequiredParamList())),
                () -> assertThat("Deleted response object property:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeleteObjectPropertyList())),
                () -> assertThat("Edited response object property type:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditObjectPropertyTypeList())),
                () -> assertThat("Edited request parameter type:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditParamTypeList()))
        );
    }

}