package com.marksandspencer.webservice;

import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import com.marksandspencer.webservice.configuration.PurchaseOrderConfig;
import com.marksandspencer.webservice.configuration.UserConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
@TestPropertySource(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration")
public class RegressionTest {

    private static final String GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF = "/api/purchaseorder/v1/details/0932080101?applicationName=test";

    private static final String GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF_POST = "/api/purchaseorder/v1/details?applicationName=test";

    private static final String BODY_POST_INITIAL_ORDER_REF_JSON = "{\"initialOrderRefs\": [\"0932080101\"],\"searchAttribute\":\"\",\"searchValues\": [\"\"]}";

    private static final String GET_PURCHASE_ORDER_BY_ORDER_NUMBERS = "/api/purchaseorder/v1/details/ordernumber?applicationName=test";

    private static final String BODY_POST_ORDER_NUMBERS_JSON = "{\"orderNumbers\": [\"2110969510\"],\"searchAttribute\":\"\",\"searchValues\": [\"\"]}";

    private static final String GET_ALL_PURCHASE_ORDERS_FOR_PID = "/api/purchaseorder/v1/listing?ProductId=000000000021000107&applicationName=test";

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

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = purchaseOrderConfig.getEndpoint() + ":" + port;
    }

    @Test
    void shouldGetPurchaseOrderByInitialOrderRefBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPurchaseOrderByInitialOrderRefPostMethodBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_INITIAL_ORDER_REF_JSON).post(path + GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF_POST);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_INITIAL_ORDER_REF_JSON).post(primaryHost + GET_PURCHASE_ORDER_BY_INITIAL_ORDER_REF_POST);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPurchaseOrderByOrderNumbersBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_ORDER_NUMBERS_JSON).post(path + GET_PURCHASE_ORDER_BY_ORDER_NUMBERS);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_ORDER_NUMBERS_JSON).post(primaryHost + GET_PURCHASE_ORDER_BY_ORDER_NUMBERS);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldgetAllPurchaseOrdersForPidBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ALL_PURCHASE_ORDERS_FOR_PID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ALL_PURCHASE_ORDERS_FOR_PID);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }

}
