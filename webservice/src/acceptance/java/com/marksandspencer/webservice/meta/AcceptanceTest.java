package com.marksandspencer.webservice.meta;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;

import static io.restassured.RestAssured.basic;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = Application.class)
@ActiveProfiles("test")
public class AcceptanceTest {


    @Value("${test.user.name}")
    private String user;

    @Value("${test.user.password}")
    private String password;

    @LocalServerPort
    private int port;

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private String baseUrl = "http://localhost:";

    private String purchaseOrderServiceUri = "/api/purchaseorder/v1/";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Before
    public void setup() throws IOException {
        RestAssured.authentication = basic(user, password);
    }

    @AfterAll
    public void tearOff() {


    }


    @Test
    @DisplayName("Testing /id for valid response")
    public void testGetCustomerPreferenceAPI() {
        final String path = baseUrl + port + purchaseOrderServiceUri + "id/1234";
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll("Testing for /id API failed",
                () -> Assert.assertTrue("Status is not 200 OK", response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat("Response is not matching with schema", response.body().asString(), matchesJsonSchemaInClasspath("contract/raml/targets/PurchaseOrder.json")));
    }
}
