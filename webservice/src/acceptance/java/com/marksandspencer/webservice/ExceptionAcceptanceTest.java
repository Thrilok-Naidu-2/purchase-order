package com.marksandspencer.webservice;


import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ServerException;
import com.marksandspencer.webservice.exception.ValidationException;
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

    private static final String ERROR_MESSAGE = "test error message that should be output in response body";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @MockBean(name = "purchaseOrderController")
    private PurchaseOrderController mockPurchaseOrderController;

    private static String MESSAGE = "message";

    @Test
    @DisplayName("Testing POST/will return  Server Exception for invalid Order Number")
    public void testForServerExceptionForJsonSchemaLoadException() {
        when(mockPurchaseOrderController.getPurchaseOrderByOrderNumbers(any(), any())).thenThrow(new ServerException(ERROR_MESSAGE));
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
                .body(MESSAGE, containsString(ERROR_MESSAGE));
    }

    @Test
    @DisplayName("Testing GET/will return  NoPurchaseOrderFoundException for empty Initial Order Reference")
    public void testForNoPurchaseOrderFoundExceptionForInvalidInitialsOrderRef() {
        when(mockPurchaseOrderController.getPurchaseOrderByInitialOrderRef(any())).thenThrow(new NoPurchaseOrderFoundException(ERROR_MESSAGE));
        final String path = baseUrl + port + purchaseOrderServiceUri + "details/" + "123456" + APPLICATION_NAME_AS_FIRST_PARAM;;
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_NOT_FOUND)
                .body(MESSAGE, containsString(ERROR_MESSAGE));

    }

    @Test
    @DisplayName("Testing GET/will return  ValidationException for Initial Order Reference as zero")
    public void testForValidationExceptionForInitialsOrderRefAsZero() {
        when(mockPurchaseOrderController.getPurchaseOrderByInitialOrderRef(any())).thenThrow(new ValidationException(ERROR_MESSAGE));
        final String path = baseUrl + port + purchaseOrderServiceUri + "details/" + "0" + APPLICATION_NAME_AS_FIRST_PARAM;;
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE, containsString(ERROR_MESSAGE));
    }
}
