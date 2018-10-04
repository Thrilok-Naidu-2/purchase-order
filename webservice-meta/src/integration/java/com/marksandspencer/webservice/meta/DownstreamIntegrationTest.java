package com.marksandspencer.webservice.meta;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = WebServiceMetaApplication.class)
@ActiveProfiles("test")
public class DownstreamIntegrationTest {

    @Value("${test.user.name}")
    private String username;

    @Value("${test.user.password}")
    private String password;

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Before
    public void setUp() {
        RestAssured.authentication = basic(username, password);
    }

    @Test()
    public void shouldGetTabData() {
        final String path = baseUrl + port + META_SERVICE_GETTABDATA_PATH;
        given()
                .config(relaxedValidationConfig)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(Matchers.containsString("tabData"));
    }
}
