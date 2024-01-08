package com.marksandspencer.webservice.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.request.OrderNumbers;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderDetailsListWrapper;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderDetailListingWrapper;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderDetailsListingWrapper;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderListingWrapper;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import com.marksandspencer.webservice.exception.ServerException;
import com.marksandspencer.webservice.exception.ValidationException;
import com.marksandspencer.webservice.service.PurchaseOrderService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.v3.oas.annotations.Operation;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

import static java.util.Optional.ofNullable;

@RestController
@RequestMapping(value = "/api/purchaseorder", produces = {"application/json"})
public class PurchaseOrderController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private PurchaseOrderService purchaseOrderService;

    private Integer maximumPageSizeForPo = 100;

    private static final String INITIAL_ORDER_REFS_POST_REQUEST_SCHEMA = "/contract/raml/requests/request-initial-order-ref.schema.json";

    private static final String ORDER_NUMBERS_POST_REQUEST_SCHEMA = "/contract/raml/requests/request-order-numbers.schema.json";

    @Autowired
    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @Operation(description = "This will return  details of purchase made with Initial Order Reference")
    @GetMapping(value = "/v1/details/{initialOrderRef}", produces = "application/json")
    public ResponseEntity<List<PurchaseOrder>> getPurchaseOrderByInitialOrderRef(@PathVariable final String initialOrderRef) {

        validateInitialOrderRef(initialOrderRef);

        List<PurchaseOrder> poList = purchaseOrderService.getPurchaseOrderByInitialOrderRef(initialOrderRef);
        logger.debug("Service has been called {} ", initialOrderRef);
        return new ResponseEntity<>(poList, HttpStatus.OK);
    }

    @Operation(summary = "This will return a list of all the Purchase Orders with some key attributes and the hypermedia for paging.")
    @PostMapping(value = "/v1/details", consumes = {"application/json"}, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page (1..100)"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<PurchaseOrderListingWrapper> getPurchaseOrderByInitialOrderRef(final Pageable pageable, @RequestBody final InitialOrderRefs initialOrderRefs) {
        validateInitialOrderRef(initialOrderRefs);
        Page<PurchaseOrder> poList = purchaseOrderService.getPurchaseOrderByInitialOrderRefs(pageable, initialOrderRefs);
        logger.debug("Service has been called {} ", initialOrderRefs);
        return new ResponseEntity<PurchaseOrderListingWrapper>(new PurchaseOrderListingWrapper((PageImpl<PurchaseOrder>) poList), HttpStatus.OK);
    }

    @Operation(summary = "Returns the list of Purchase Order list with the  Order Number")
    @PostMapping(value = "/v1/details/ordernumber", consumes = {"application/json"}, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page (1..100)"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<PurchaseOrderDetailsListingWrapper> getPurchaseOrderByOrderNumbers(final Pageable pageable, @RequestBody final OrderNumbers orderNumbers) {
        validateOrderNumbersRequest(orderNumbers);
        Page<PurchaseOrder> poList = purchaseOrderService.getPurchaseOrderByOrderNumbers(pageable, orderNumbers);
        logger.debug("getPurchaseOrderByOrderNumbers service has been called {} ", orderNumbers);
        return new ResponseEntity<PurchaseOrderDetailsListingWrapper>((MultiValueMap<String, String>) new PurchaseOrderListingWrapper((PageImpl<PurchaseOrder>) poList), HttpStatus.OK);
    }

    @Operation(summary = "This will return a list of all the purchase with some key attributes and the hypermedia for paging.")
    @GetMapping(value = "/v1/listing", produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page (1..100)"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<PurchaseOrderDetailsListWrapper> getAllPurchaseOrdersForPid(final Pageable pageable,
                                                                                        @RequestParam(value = "ProductId", required = false) final String productId,
                                                                                        @RequestParam(value = "DeliveryDateFrom", required = false) final String deliveryDateFrom,
                                                                                        @RequestParam(value = "DeliveryDateTo", required = false) final String deliveryDateTo,
                                                                                        @RequestParam(value = "OrderType", required = false) final OrderType orderType,
                                                                                        @RequestParam(value = "purchaseOrderType", required = false) final PurchaseOrderType purchaseOrderType

    ) {
        if (pageable.getPageSize() > maximumPageSizeForPo) {
            throw new ValidationException("Page size has exceeded the maximum limit of " + maximumPageSizeForPo);
        }
        return new ResponseEntity<PurchaseOrderDetailsListWrapper>(new PurchaseOrderDetailsListWrapper((PageImpl<PurchaseOrderWrapper>) purchaseOrderService.getPurchaseOrderListingsByDate(productId, pageable, deliveryDateFrom, deliveryDateTo, orderType, ofNullable(purchaseOrderType))), HttpStatus.OK);
    }

    private void validateInitialOrderRef(final String initialOrderRef) {
        if ("0".equals(initialOrderRef)) {
            throw new ValidationException("Zero cannot used to get purchase order");
        }
    }

    private void validateInitialOrderRef(final InitialOrderRefs initialOrderRefs) {
        if (initialOrderRefs.getInitialOrderRefs() != null && initialOrderRefs.getInitialOrderRefs().contains("0")) {
            throw new ValidationException("Zero cannot used to get purchase order");
        }

        try {
            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(initialOrderRefs, "resource:" + INITIAL_ORDER_REFS_POST_REQUEST_SCHEMA);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }
        } catch (IOException | ProcessingException e) {
            throw new ServerException("Unable to load json schema");
        }
    }


    private void validateOrderNumbersRequest(final OrderNumbers orderNumbers) {

        try {
            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(orderNumbers, "resource:" + ORDER_NUMBERS_POST_REQUEST_SCHEMA);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }
        } catch (IOException | ProcessingException e) {
            throw new ServerException("Unable to load json schema");
        }

    }

}
