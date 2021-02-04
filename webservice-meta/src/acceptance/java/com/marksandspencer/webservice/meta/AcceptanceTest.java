package com.marksandspencer.webservice.meta;

import com.marksandspencer.extensions.MongoContainerExtension;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = WebServiceMetaApplication.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

    @Value("${test.user.name}")
    private String username;

    @Value("${test.user.password}")
    private String password;

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Before
    public void setUp() {
        RestAssured.authentication = basic(username, password);
    }

    @Test
    public void shouldGetTabData() {
        final String path = baseUrl + port + META_SERVICE_GETTABDATA_PATH;
        given()
                .config(relaxedValidationConfig)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(containsString("tabData"));
    }
}
