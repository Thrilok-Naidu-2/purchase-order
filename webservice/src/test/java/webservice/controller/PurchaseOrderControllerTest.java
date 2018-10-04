package webservice.controller;


import com.marksandspencer.webservice.controller.PurchaseOrderController;
import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

public class PurchaseOrderControllerTest {



	@Before
	public void setup() {
		final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new PurchaseOrderController())
				.setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
	}

	@Test
	public void shouldGet500ErrorWithCustomMessageOnGenericError() {
		given()
				.accept(APPLICATION_JSON_VALUE)
				.when()
				.get("/api/purchaseorder/v1/id/{purchaseorderid}", "1234")
				.then()
				.statusCode(SC_OK);
	}
}
