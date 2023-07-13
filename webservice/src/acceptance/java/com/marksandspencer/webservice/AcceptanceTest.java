package com.marksandspencer.webservice;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.request.OrderNumbers;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ServerException;
import com.marksandspencer.webservice.exception.ValidationException;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = Application.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "management.health.probes.enabled=true"})
public class AcceptanceTest {

    private static final String PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_DATES_EXAMPLE_JSON = "purchase-order-list-by-product-id-dates.example.json";

    private static final String PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_TODATE_EXAMPLE_JSON = "purchase-order-list-by-product-id-todate.example.json";

    private static final String PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_FROMDATE_EXAMPLE_JSON = "purchase-order-list-by-product-id-fromdate.example.json";

    private static final String PURCHASE_ORDER_LISTING_PAGED_200_BY_PURCHASE_ORDER_TYPE_EXAMPLE_JSON = "purchase-order-list-by-purchase-order-type.example.json";

    private static final String CONTRACT_RAML_HEALTH_RESPONSE_JSON = "contract/raml/responses/get-health-response.schema.json";

    private static final String ORDER_NUMBER_1 = "0000000011600594";

    private static final String ORDER_NUMBER_2 = "0000000011600593";

    private static final String ORDER_NUMBER_3 = "0000000011600595";

    private static final String ORDER_NUMBER_4 = "0000000011600596";

    private static final String ORDER_NUMBER_5 = "0000000011600597";

    private String healthAPI = "/actuator/purchaseorder/health/readiness";

    private final String message = "message";

    private String baseUrl = "http://localhost:";

    private String postpurchaseorderUri = "/api/purchaseorder/v1/";

    private String postPOPath1 = "details/ordernumber?applicationName=purchaseorder";

    private String postPOPath2 = "details?applicationName=purchaseorder";

    private static final String BODY_POST_MALFORMED_ORDERNUM_JSON = "{\"orderNumbers\": }\"X\"}";

    private static final String errorMessageForMalformedJson = "JSON parse error: Unexpected character ('}' (code 125))";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @MockBean(name = "purchaseOrderController")
    private PurchaseOrderController mockPurchaseOrderController;

    @Value("${test.user.name}")
    private String user;

    @Value("${test.user.password}")
    private String password;

    @LocalServerPort
    private int port;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    private static List<PurchaseOrder> purchaseOrderList = null;

    private static final String APPLICATION_NAME_AS_FIRST_PARAM = "?applicationName=test";

    private static final String APPLICATION_NAME_AS_PARAM = "&applicationName=test";

    private static final String INITIAL_ORDER_REF = "030";

    private static final String INITIAL_ORDER_REF_2 = "043";

    private static final String INITIAL_ORDER_REF_END_POINT = "details/";

    private static final String ORDER_NUMBERS_END_POINT = "details/ordernumber/";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-order-listing-by-product-id-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_MULTIPLE_PAGING_200_EXAMPLE_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-multiple-paging-200.example.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_SINGLE_PAGING_200_EXAMPLE_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-single-paging-200.example.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_PAGING_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_ORDER_NUMBERS_PAGING_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-order-numbers-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_EXAMPLE_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-200.example.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_ORDER_NUMBERS_MULTIPLE_PAGING_200_EXAMPLE_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-order-numbers-single-paging-200.example.json";

    private static final String PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_EXAMPLE_JSON = "purchase-order-list-by-product-id.example.json";

    public static final String LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT = "listing";

    private static final String SCHEMA_ERROR = "Response is not matching with schema";

    private String baseUri = "http://localhost:";

    private String purchaseOrderServiceUri = "/api/purchaseorder/v1/";

    private static final String BODY_POST_VALID_ORDER_TYPE_JSON = "{\"orderNumbers\": [\"0000000011600593\"]\"}";

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @BeforeEach
    public void setUp() throws IOException {
        purchaseOrderList = givenPurchaseOrderList("purchase-order-listing.example.json");
        RestAssured.authentication = basic(user, password);
    }

    @AfterEach
    public void tearDown() {
        purchaseOrderRepository.deleteAll();
    }


    @Test
    @DisplayName("Testing GET /initialOrderRef for valid response")
    public void testGetPurchaseOrderAPI() {
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT + purchaseOrderList.get(0).getInitialOrderRef() + APPLICATION_NAME_AS_FIRST_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);
        response.then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK);

        assertAll(
                //() -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(FileUtils.readFile(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_EXAMPLE_JSON), response.getBody().asString(), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing GET /initialOrderRef API for invalid initialOrderRef")
    public void testGetPurchaseOrderWithInvalidInitialOrderRef() {
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT + "invalidInitialOrderRef" + APPLICATION_NAME_AS_FIRST_PARAM;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Testing POST /initialOrderRef for valid response")
    public void testGetPurchaseOrderAPIByMultipleInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList(INITIAL_ORDER_REF, INITIAL_ORDER_REF_2));
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT + APPLICATION_NAME_AS_FIRST_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(initialOrderRefs).post(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_PAGING_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(FileUtils.readFile(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_SINGLE_PAGING_200_EXAMPLE_JSON), response.getBody().asString(), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing POST /initialOrderRef for valid response")
    public void testGetPurchaseOrderAPIByMultipleInitialOrderRefMultiPage() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList(INITIAL_ORDER_REF, INITIAL_ORDER_REF_2));
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT + "?page=1&size=3" + APPLICATION_NAME_AS_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(initialOrderRefs).post(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_PAGING_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(FileUtils.readFile(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_MULTIPLE_PAGING_200_EXAMPLE_JSON), response.getBody().asString(), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing POST /initialOrderRef API for invalid initialOrderRef")
    public void testGetPurchaseOrderWithInvalidMultipleInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList("invalidInitialOrderRef"));
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT + APPLICATION_NAME_AS_FIRST_PARAM;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(initialOrderRefs).post(path).then().statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Testing POST /initialOrderRef API for Empty initialOrderRef")
    public void testGetPurchaseOrderWithEmptyInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Collections.emptyList());
        final String path = baseUrl + port + purchaseOrderServiceUri + INITIAL_ORDER_REF_END_POINT;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(initialOrderRefs).post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    private List<PurchaseOrder> givenPurchaseOrderList(String path) throws IOException {
        List<PurchaseOrder> expectedPurchaseOrder = getPurchaseOrderListFromFile(path);
        purchaseOrderRepository.saveAll(expectedPurchaseOrder);
        return expectedPurchaseOrder;
    }

    private List<PurchaseOrder> getPurchaseOrderListFromFile(final String path) throws IOException {
        JsonNode jsonNode = FileUtils.getJsonFromFile(path);
        ObjectMapper jsonObjectMapper = new ObjectMapper();
        ObjectReader reader = jsonObjectMapper.readerFor(new TypeReference<List<PurchaseOrder>>() {
        });
        return reader.readValue(jsonNode);
    }


    @Test
    @DisplayName("Testing GET /listing for valid response")
    public void testGetPurchaseOrderListingByProductId() throws NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?ProductId="
                + purchaseOrderList.get(0).getLineItems().get(0).getProductId() + APPLICATION_NAME_AS_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile(PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_EXAMPLE_JSON), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing GET productId API for invalid productId")
    public void testGetPurchaseOrderWithInvalidProductId() throws NoPurchaseOrderFoundException, ValidationException {
        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?ProductId=000" + APPLICATION_NAME_AS_PARAM;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_NOT_FOUND);
    }


    @Test
    @DisplayName("Testing GET /listing with date range")
    public void testGetPurchaseOrderListingByProductIdAndDates() throws NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?ProductId=" + purchaseOrderList.get(0).getLineItems().get(0).getProductId() + "&DeliveryDateFrom=" + purchaseOrderList.get(0).getRequestedDeliveryDate()
                + "&DeliveryDateTo=" + purchaseOrderList.get(0).getRequestedDeliveryDate() + APPLICATION_NAME_AS_PARAM;

        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile(PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_DATES_EXAMPLE_JSON), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing GET /listing with fromdate empty")
    public void testGetPurchaseOrderListingByProductIdAndToDate() throws NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?ProductId=" + purchaseOrderList.get(0).getLineItems().get(0).getProductId()
                + "&DeliveryDateTo=" + purchaseOrderList.get(0).getRequestedDeliveryDate() + APPLICATION_NAME_AS_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);
        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile(PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_TODATE_EXAMPLE_JSON), JSONCompareMode.LENIENT);
    }

    @Test
    @DisplayName("Testing GET /listing with todate empty")
    public void testGetPurchaseOrderListingByProductIdAndFromDate() throws  NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?ProductId=" + purchaseOrderList.get(0).getLineItems().get(0).getProductId()
                + "&DeliveryDateFrom=" + purchaseOrderList.get(0).getRequestedDeliveryDate() + APPLICATION_NAME_AS_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile(PURCHASE_ORDER_LISTING_PAGED_200_FOR_PRODUCT_ID_WITH_FROMDATE_EXAMPLE_JSON), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing GET /listing with purchase order type")
    public void testGetPurchaseOrderListingByPurchaseOrderType() throws NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?purchaseOrderType=" + PurchaseOrderType.ZP2.name() + APPLICATION_NAME_AS_PARAM;

        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(response.getBody().asString(), FileUtils.readFile(PURCHASE_ORDER_LISTING_PAGED_200_BY_PURCHASE_ORDER_TYPE_EXAMPLE_JSON), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing GET /listing with invalid purchase order type")
    public void testPurchaseOrderListingByInvalidPurchaseOrderType() throws  NoPurchaseOrderFoundException, ValidationException {

        final String path = baseUrl + port + purchaseOrderServiceUri + LISTING_FOR_PRODUCT_BY_DATE_PRODUCT_ID_ENDPOINT + "?purchaseOrderType=xxx" + APPLICATION_NAME_AS_PARAM;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST);

    }

    @Test
    @DisplayName("Testing GET/will return  NoPurchaseOrderFoundException for empty Initial Order Reference")
    public void testForNoPurchaseOrderFoundExceptionForInvalidInitialsOrderRef() {
        final String path = baseUrl + port + purchaseOrderServiceUri + "details/" + "123456" + APPLICATION_NAME_AS_FIRST_PARAM;;
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Testing GET/will return  ValidationException for Initial Order Reference as zero")
    public void testForValidationExceptionForInitialsOrderRefAsZero() {
        final String path = baseUrl + port + purchaseOrderServiceUri + "details/" + "0" + APPLICATION_NAME_AS_FIRST_PARAM;;
        RestAssured.given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_BAD_REQUEST)
            .body("message", containsString("Zero cannot used to get purchase order"));
    }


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

    /**
     * If you have made a change and rerun from this method you won't see the changes reflected.
     * Instead, run the cleanDerefFiles task and the derefSchema task before rerunning this test.
     */
//    @Test
//    @DisplayName("Testing API RAML for schema and example validation")
//    public void shouldValidateRamlForApiConsole() {
//        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
//        validationResults.forEach(validationResult -> System.out.println(validationResult));
//        assertTrue(validationResults.isEmpty());
//    }

    @Test
    @DisplayName("Testing POST /details/ordernumber for valid response")
    public void testGetPurchaseOrderAPIByMultipleOrderNumbersMultiPage() {
        OrderNumbers orderNumbers = new OrderNumbers();
        orderNumbers.setOrderNumbers(Arrays.asList(ORDER_NUMBER_1, ORDER_NUMBER_2, ORDER_NUMBER_3, ORDER_NUMBER_4, ORDER_NUMBER_5));
        final String path = baseUrl + port + purchaseOrderServiceUri + ORDER_NUMBERS_END_POINT + APPLICATION_NAME_AS_FIRST_PARAM;
        Response response = RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(orderNumbers).post(path);

        assertAll(
                () -> Assertions.assertTrue(response.getStatusCode() == HttpStatus.SC_OK),
                () -> assertThat(SCHEMA_ERROR, response.body().asString(), matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_ORDER_NUMBERS_PAGING_200_SCHEMA_JSON))
        );
        JSONAssert.assertEquals(FileUtils.readFile(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_ORDER_NUMBERS_MULTIPLE_PAGING_200_EXAMPLE_JSON), response.getBody().asString(), JSONCompareMode.LENIENT);

    }

    @Test
    @DisplayName("Testing POST /details/ordernumber  for Empty OrderNumbers")
    public void testGetPurchaseOrderWithEmptyOrderNumbers() {
        OrderNumbers orderNumbers = new OrderNumbers();
        orderNumbers.setOrderNumbers(Collections.emptyList());
        final String path = baseUrl + port + purchaseOrderServiceUri + ORDER_NUMBERS_END_POINT + APPLICATION_NAME_AS_FIRST_PARAM;
        RestAssured.given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(orderNumbers).post(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST);
    }

//    @Test
//    @DisplayName("Test to verify the standard CORS response ")
//    public void testRequestAndStandardCorsResponse() throws ServletException, IOException {
//
//        //CorsFilter corsFilter = webSecurityConfig.corsFilter();
//
//        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
//        request.addHeader("Origin", ALLOWED_ORIGIN);
//
//        MockHttpServletResponse response = new MockHttpServletResponse();
//        FilterChain filterChain = newMockFilterChain();
//        //corsFilter.doFilter(request, response, filterChain);
//
//        Assertions.assertEquals(ALLOWED_ORIGIN, response.getHeaderValue("Access-Control-Allow-Origin"));
//        Assertions.assertEquals(200, response.getStatus());
//    }
//
//    @Test
//    @DisplayName("Test to verify the CORS response to an unknown site")
//    public void testRequestWithMaliciousOrigin() throws ServletException, IOException {
//
//        CorsFilter corsFilter = webSecurityConfig.corsFilter();
//
//        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
//        request.addHeader("Origin", MALICIOUS_ORIGIN);
//        request.addHeader("X-Requested-With", "XMLHttpRequest");
//
//        MockHttpServletResponse response = new MockHttpServletResponse();
//        FilterChain filterChain = newMockFilterChain();
//        corsFilter.doFilter(request, response, filterChain);
//
//        Assertions.assertEquals(403, response.getStatus());
//    }
//
    @Test
    @DisplayName("Testing Health API")
    public void shouldGetHealthEndpoint() {

        final String path = baseUrl + port + healthAPI;
        given().get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_HEALTH_RESPONSE_JSON));
    }

//    private static FilterChain newMockFilterChain() {
//        return (request, response) -> {
//            //do nothing
//        };
//    }

    @Test
    public void shouldThrowExceptionForMalformedJson() {
        final String postpath1 = baseUri + port + postpurchaseorderUri + postPOPath1 ;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_MALFORMED_ORDERNUM_JSON)
                .post(postpath1).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(message, StringContains.containsString(errorMessageForMalformedJson))
                .and().body(message, StringContains.containsString("Error Reference:"));
        final String postpath2 = baseUri + port + postpurchaseorderUri + postPOPath2 ;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_MALFORMED_ORDERNUM_JSON)
                .post(postpath2).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(message, StringContains.containsString(errorMessageForMalformedJson))
                .and().body(message, StringContains.containsString("Error Reference:"));
    }
}
