package com.marksandspencer.webservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.apache.commons.io.FileUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping(value = "/api/purchaseorder", produces = {"application/json"})
public class PurchaseOrderController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@RequestMapping(value = "/v1/id/{purchaseOrderId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<PurchaseOrder> getPurchaseOrderById(@PathVariable final String purchaseOrderId) throws IOException {
		String fileContents = FileUtils.readFileToString(new File(getClass().getClassLoader().getResource("contract/raml/responses/purchase-order.example.json").getFile()));
		JSONObject jsonObject = new JSONObject(fileContents);
		ObjectMapper mapper = new ObjectMapper();
		PurchaseOrder po = mapper.readValue(jsonObject.toString(), PurchaseOrder.class);
		po.getPayload().setOrderNumber(purchaseOrderId);
		logger.info("Service has been called {} ", purchaseOrderId);
		return new ResponseEntity<>(po, HttpStatus.OK);
	}
}
