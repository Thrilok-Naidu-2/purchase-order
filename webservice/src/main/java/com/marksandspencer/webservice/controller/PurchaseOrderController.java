package com.marksandspencer.webservice.controller;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderDetailsList;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderDetailsListWrapper;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderListWrapper;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.service.PurchaseOrderService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/purchaseorder", produces = {"application/json"})
public class PurchaseOrderController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private PurchaseOrderService purchaseOrderService;

	@Autowired
	public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
		this.purchaseOrderService = purchaseOrderService;
	}

	@RequestMapping(value = "/v1/initialOrderRef/{initialOrderRef}", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<List<PurchaseOrder>> getPurchaseOrderByInitialOrderRef(@PathVariable final String initialOrderRef) throws IOException, URISyntaxException, NoPurchaseOrderFoundException {
		List<PurchaseOrder> polist = purchaseOrderService.getPurchaseOrderByInitialOrderRef(initialOrderRef);
		logger.info("Service has been called {} ", initialOrderRef);
		return new ResponseEntity<>(polist, HttpStatus.OK);
	}


	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams( {
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})

	public ResponseEntity<PurchaseOrderListWrapper> getAllPurchaseOrders(final Pageable pageable) {
		return new ResponseEntity(new PurchaseOrderListWrapper((PageImpl<PurchaseOrderList>) purchaseOrderService.getPurchaseOrderListings(pageable)), HttpStatus.OK);
	}


	@RequestMapping(value = "/v1/listingforproductbydate/productId/{productId}", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams( {
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	public ResponseEntity<PurchaseOrderList> getAllPurchaseOrdersForPid(@PathVariable final String productId, final Pageable pageable,
																		@RequestParam(value = "DeliveryDateFrom", required = false) final String DeliveryDateFrom,
																		@RequestParam(value = "DeliveryDateTo", required = false) final String DeliveryDateTo

	) {
		return new ResponseEntity(new PurchaseOrderDetailsListWrapper((PageImpl<PurchaseOrderDetailsList>) purchaseOrderService.getPurchaseOrderListingsByDate(productId, pageable, DeliveryDateFrom, DeliveryDateTo)), HttpStatus.OK);
	}

}
