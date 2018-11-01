package com.marksandspencer.webservice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;


import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.Assert;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.io.IOException;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = Application.class)
@ActiveProfiles("test")
public class AcceptanceTest {


    @Value("${test.user.name}")
    private String user;

    @Value("${test.user.password}")
    private String password;

    @LocalServerPort
    private int port;


    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    private List<PurchaseOrder> purchaseOrderList = null;

    private static final String INITIAL_ORDER_REF = "030";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private String baseUrl = "http://localhost:";

    private String purchaseOrderServiceUri = "/api/purchaseorder/v1/";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());



    @BeforeEach
    public void setUp() throws IOException {
        RestAssured.authentication = basic(user, password);
        purchaseOrderList = givenPurchaseOrderList("contract/raml/responses/purchase-order-list.example.json");
    }


    @AfterEach
    public void tearDown() {
        purchaseOrderRepository.deleteAll();
    }


    @Test
    @DisplayName("Testing GET /initialOrderRef for valid response")
    public void testGetPurchaseOrderAPI() throws InterruptedException {

        final String path = baseUrl + port + purchaseOrderServiceUri + "initialOrderRef/" + purchaseOrderList.get(0).getInitialOrderRef();
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll("Testing Purchase Order message to be saved",
                () -> Assert.assertTrue("Status is not 200 OK", response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat("Response is not matching with schema", response.body().asString(), matchesJsonSchemaInClasspath("contract/raml/responses/purchase-order-list.schema.json"))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile("contract/raml/responses/purchase-order-list.example.json"), JSONCompareMode.LENIENT);

    }



    @Test
    @DisplayName("Testing GET /initialOrderRef API for invalid initialOrderRef")
    public void testGetPurchaseOrderWithInvalidInitialOrderRef() {
        final String path = baseUrl + port + purchaseOrderServiceUri + "initialOrderRef/invalidInitialOrderRef";
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
    }


    private List<PurchaseOrder> givenPurchaseOrderList(String path) throws IOException {
        List<PurchaseOrder> expectedPurchaseOrder = getPurchaseOrderListFromFile(path);
        purchaseOrderRepository.saveAll(expectedPurchaseOrder);
        return expectedPurchaseOrder;
    }


    private List<PurchaseOrder> getPurchaseOrderListFromFile(final String path) throws IOException {
        JsonNode jsonNode = FileUtils.getJsonFromFile(path);
        ObjectMapper jsonObjectMapper = new ObjectMapper();
        ObjectReader reader = jsonObjectMapper.readerFor(new TypeReference<List<PurchaseOrder>>() {});
        return reader.readValue(jsonNode);
    }
}


