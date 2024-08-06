package webservice.controller;


import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ValidationException;
import com.marksandspencer.webservice.factory.PurchaseOrderFactory;
import com.marksandspencer.webservice.service.impl.PurchaseOrderServiceImpl;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@ExtendWith(MockitoExtension.class)
public class PurchaseOrderControllerTest {


    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String INITIAL_ORDER_REF = "030";

    private static final String PRODUCT_ID = "000000021200085001";

    private static final String INITIAL_ORDER_REF_2 = "031";

    private static final String LISTING_BY_DATE_PATH = "/api/purchaseorder/v1/listing?applicationName=test";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final int PAGE_TOTAL_ELEMENTS = 10;

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 100;

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-order-listing-by-product-id-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-purchase-orders-by-initial-order-ref-paging-200.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_PAGED_200_SCHEMA_JSON = "contract/raml/responses/get-purchase-order-listing-paging-200.schema.json";

    PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

    private final PageImpl<PurchaseOrderList> defaultPurchaseOrderList = new PageImpl<PurchaseOrderList>(PurchaseOrderFactory.getPurchaseOrderListing(), pageRequest, PAGE_TOTAL_ELEMENTS);

    private final PageImpl<PurchaseOrderWrapper> defaultPurchaseOrderDetailsList = new PageImpl<PurchaseOrderWrapper>(PurchaseOrderFactory.getPurchaseOrderWrapperList(), pageRequest, PAGE_TOTAL_ELEMENTS);

    private final PageImpl<PurchaseOrder> purchaseOrderDetailsListPage = new PageImpl<PurchaseOrder>(PurchaseOrderFactory.getPurchaseOrderList(Arrays.asList("0123", "0456")), pageRequest, PAGE_TOTAL_ELEMENTS);


    @Mock
    private PurchaseOrderServiceImpl purchaseOrderService;

    @InjectMocks
    private PurchaseOrderController purchaseOrderController;

    @BeforeEach
    public void setup() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(purchaseOrderController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);

    }


    @Test
    public void shouldGet200ForValidInitialOrderRef() {
        when(purchaseOrderService.getPurchaseOrderByInitialOrderRef(INITIAL_ORDER_REF)).thenReturn(PurchaseOrderFactory.createPurchaseOrderListForInitialOrderRef(INITIAL_ORDER_REF));
        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get("/api/purchaseorder/v1/details/{initialOrderRef}?applicationName=test", INITIAL_ORDER_REF)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_200_SCHEMA_JSON));
    }


    @Test
    public void shouldGet404ForInvalidInitialOrderRef() {
        when(purchaseOrderService.getPurchaseOrderByInitialOrderRef("000")).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given InitialOrderRef"));
        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get("/api/purchaseorder/v1/details/{initialOrderRef}?applicationName=test", "000")
                .then()
                .statusCode(SC_NOT_FOUND);
    }

    @Test
    public void shouldGet400ForInitialOrderRefZero() {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get("/api/purchaseorder/v1/details/{initialOrderRef}?applicationName=test", "0")
                .then()
                .statusCode(SC_BAD_REQUEST);
    }

    @Test
    public void shouldGet200ForValidMultipleInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList(INITIAL_ORDER_REF, INITIAL_ORDER_REF_2));

        when(purchaseOrderService.getPurchaseOrderByInitialOrderRefs(any(Pageable.class), any(InitialOrderRefs.class))).thenReturn(purchaseOrderDetailsListPage);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(initialOrderRefs)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .post("/api/purchaseorder/v1/details?applicationName=test")
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LIST_FOR_INITIAL_ORDER_REF_PAGED_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGet404ForInvalidMultipleInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList("000"));

        when(purchaseOrderService.getPurchaseOrderByInitialOrderRefs(any(Pageable.class), any(InitialOrderRefs.class))).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given InitialOrderRef"));
        given()
                .accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(initialOrderRefs)
                .when()
                .post("/api/purchaseorder/v1/details?applicationName=test")
                .then()
                .statusCode(SC_NOT_FOUND);
    }

    @Test
    public void shouldGet400ForEmptyInitialOrderRef() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Collections.emptyList());
        given()
                .accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(initialOrderRefs)
                .when()
                .post("/api/purchaseorder/v1/details?applicationName=test")
                .then()
                .statusCode(SC_BAD_REQUEST);
    }

    @Test
    public void shouldGet400ForZeroIncludedInitialOrderRefs() {
        InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
        initialOrderRefs.setInitialOrderRefs(Arrays.asList(INITIAL_ORDER_REF, "0"));
        given()
                .accept(APPLICATION_JSON_VALUE)
                .contentType(ContentType.JSON).body(initialOrderRefs)
                .when()
                .post("/api/purchaseorder/v1/details?applicationName=test")
                .then()
                .statusCode(SC_BAD_REQUEST);
    }


    @Test
    public void shouldGetPurchaseOrderListingForProductIdJson() throws Exception {
        when(purchaseOrderService.getPurchaseOrderListingsByDate(anyString(), any(Pageable.class), any(), any(), any(), any())).thenReturn(defaultPurchaseOrderDetailsList);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam("ProductId", PRODUCT_ID)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(LISTING_BY_DATE_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PURCHASE_ORDER_LISTING_FOR_PRODUCT_ID_200_SCHEMA_JSON));

        verify(purchaseOrderService, times(1)).getPurchaseOrderListingsByDate(anyString(), any(Pageable.class), any(), any(), any(), any());
    }

    @Test
    public void shouldGetErrorForInvalidProductId() throws NoPurchaseOrderFoundException, ValidationException {
        when(purchaseOrderService.getPurchaseOrderListingsByDate(anyString(), any(Pageable.class), any(), any(), any(), any())).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given Product Id"));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam("ProductId", 000)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(LISTING_BY_DATE_PATH)
                .then()
                .statusCode(SC_NOT_FOUND);

        verify(purchaseOrderService, times(1)).getPurchaseOrderListingsByDate(anyString(), any(Pageable.class), any(), any(), any(), any());
    }

    @Test
    public void shouldThrowExceptionForGetPurchaseOrderListingForInvalidPageSize() throws Exception {

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam("ProductId", PRODUCT_ID)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, 101)
                .when()
                .get(LISTING_BY_DATE_PATH)
                .then()
                .statusCode(SC_BAD_REQUEST);
    }

}
