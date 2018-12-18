package com.marksandspencer.webservice.service.impl;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderDetailsList;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ValidationException;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;
import com.marksandspencer.webservice.service.PurchaseOrderService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;
import static org.springframework.util.ObjectUtils.isEmpty;


@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final PageRequest defaultPageRequest = new PageRequest(0, 2);

    @Autowired
    public PurchaseOrderServiceImpl(final PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }


    @Override
    public List<PurchaseOrder> getPurchaseOrderByInitialOrderRef(final String initialOrderRef) {
        final List<PurchaseOrder> polist = purchaseOrderRepository.findByInitialOrderRef(initialOrderRef);
        if (CollectionUtils.isEmpty(polist)) {
            throw new NoPurchaseOrderFoundException("PurchaseOrder with initial order reference id " + initialOrderRef + " could not be found");
        }
        return polist;
    }


    @Override
    public Page<PurchaseOrderDetailsList> getPurchaseOrderListingsByDate(String productId, final Pageable pageable, final String deliveryDateFrom, String deliveryDateTo) throws ValidationException, NoPurchaseOrderFoundException {
        Page<PurchaseOrder> pagePurchaseOrder = null;
        if (isNotEmpty(deliveryDateFrom) || isNotEmpty(deliveryDateTo)) {

            LocalDate deliveryFromDate = null;
            LocalDate deliveryToDate = null;
            try {
                if (deliveryDateFrom != null) {
                    deliveryFromDate = dateParser(deliveryDateFrom);
                }
                if (deliveryDateTo != null) {
                    deliveryToDate = dateParser(deliveryDateTo);
                }

            } catch (DateTimeParseException dateException) {
                throw new ValidationException("Given input date is an unsupported Date Format. Only [yyyy-MM-dd] format is supported.");
            }
            pagePurchaseOrder = purchaseOrderRepository.listPurchaseOrdersByProductIdAndDates(productId, deliveryFromDate, deliveryToDate, pageable);


        } else {

            pagePurchaseOrder = purchaseOrderRepository.findByProductId(pageable, productId);
        }
        if (isEmpty(pagePurchaseOrder.getContent())) {
            throw new NoPurchaseOrderFoundException("No purchase orders found");
        }
        return pagePurchaseOrder.map(this::getPurchaseOrderDetailsListingFromPurchaseOrder);
    }


    @Override
    public Page<PurchaseOrderList> getPurchaseOrderListings(final Pageable pageable) {
        final Page<PurchaseOrder> pagePurchaseOrder = purchaseOrderRepository.findAll(pageable);
        return pagePurchaseOrder.map(this::getPurchaseOrderListingFromPurchaseOrder);
    }

    private PurchaseOrderList getPurchaseOrderListingFromPurchaseOrder(PurchaseOrder purchaseOrder) {
        PurchaseOrderList purchaseOrderlisting = new PurchaseOrderList(purchaseOrder.getOrderNumber(), purchaseOrder.getOrderType(), purchaseOrder.getMsgType(),
                purchaseOrder.getSendingLocationType(), purchaseOrder.getSendingLocationId(), purchaseOrder.getPurchDept(), purchaseOrder.getTimestamp(),
                purchaseOrder.getInitialOrderRef(), purchaseOrder.getInitialOrderDate(), purchaseOrder.getReceivingLocationType(), purchaseOrder.getReceivingLocationId(),
                purchaseOrder.getRequestedDeliveryDate(), purchaseOrder.getOrderingPartyId(), purchaseOrder.getLineItems());
        return purchaseOrderlisting;
    }

    private PurchaseOrderDetailsList getPurchaseOrderDetailsListingFromPurchaseOrder(PurchaseOrder purchaseOrder) {
        PurchaseOrderDetailsList purchaseOrderDetailsList = new PurchaseOrderDetailsList(purchaseOrder.getOrderNumber(), purchaseOrder.getOrderType(), purchaseOrder.getSendingLocationType(),
                purchaseOrder.getSendingLocationId(), purchaseOrder.getSupplierFactoryId(), purchaseOrder.getPurchDept(), purchaseOrder.getTimestamp(), purchaseOrder.getInitialOrderRef(),
                purchaseOrder.getInitialOrderDate(), purchaseOrder.getReceivingLocationType(), purchaseOrder.getReceivingLocationId(), purchaseOrder.getFobDate(), purchaseOrder.getRequestedDeliveryDate(),
                purchaseOrder.getOrderingPartyId());
        return purchaseOrderDetailsList;
    }

    private LocalDate dateParser(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.parse(date, formatter);
    }

}


