package com.marksandspencer.webservice;


import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.exception.ServerException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ExceptionAcceptanceTest {

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    private String purchaseOrderServiceUri = "/api/purchaseorder/v1/";

    private static final String APPLICATION_NAME_AS_FIRST_PARAM = "?applicationName=test";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @MockBean(name = "purchaseOrderController")
    private PurchaseOrderController mockPurchaseOrderController;

    @Test
    @DisplayName("Testing POST/will return  Server Exception for invalid Order Number")
    public void testForServerExceptionForJsonSchemaLoadException() {
        when(mockPurchaseOrderController.getPurchaseOrderByOrderNumbers(any(), any())).thenThrow(new ServerException("test error message that should be output in response body"));
        final String path = baseUrl + port + purchaseOrderServiceUri + "details/ordernumber" + APPLICATION_NAME_AS_FIRST_PARAM;
        String orderId = "0000000011600593";
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"orderNumbers\":[\""
                        + orderId
                        + "\"]"
                        + "\n}")
                .post(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body("message", containsString("test error message that should be output in response body"));
    }
}
