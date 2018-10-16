package com.marksandspencer.webservice.controller;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.factory.PurchaseOrderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URISyntaxException;

@RestController
@RequestMapping(value = "/api/purchaseorder", produces = {"application/json"})
public class PurchaseOrderController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String TIMESTAMP = "2018-10-10T04:22:56Z";

	@RequestMapping(value = "/v1/id/{purchaseOrderId}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<PurchaseOrder> getPurchaseOrderById(@PathVariable final String purchaseOrderId) throws IOException, URISyntaxException {
		PurchaseOrder po = PurchaseOrderFactory.createPurchaseOrderForIdAndTimestamp(purchaseOrderId, TIMESTAMP);
		logger.info("Service has been called {} ", purchaseOrderId);
		return new ResponseEntity<>(po, HttpStatus.OK);
	}
}
