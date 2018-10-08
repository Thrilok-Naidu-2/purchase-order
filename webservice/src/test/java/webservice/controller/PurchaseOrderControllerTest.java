package webservice.controller;


import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

public class PurchaseOrderControllerTest {


	private static final String CONTRACT_RAML_PATH = "contract/raml";

	private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/purchase-order.schema.json";

	@Before
	public void setup() {
		final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new PurchaseOrderController())
				.setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
	}

	@Test
	public void shouldGet200ForValidPurchasOrderId() {
		given()
				.accept(APPLICATION_JSON_VALUE)
				.when()
				.get("/api/purchaseorder/v1/id/{purchaseorderid}", "1234")
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTS_LISTING_PAGED_200_SCHEMA_JSON));
	}
}
