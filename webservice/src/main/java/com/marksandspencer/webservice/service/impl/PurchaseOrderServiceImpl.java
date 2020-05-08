package com.marksandspencer.webservice.service.impl;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.request.OrderNumbers;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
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
import java.util.Optional;

import static org.springframework.util.ObjectUtils.isEmpty;


@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    private static final String NO_ORDER_FOUND_MESSAGE = "No purchase orders found";

    private final PageRequest defaultPageRequest = PageRequest.of(0, 2);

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
    public Page<PurchaseOrderWrapper> getPurchaseOrderListingsByDate(String productId, final Pageable pageable, final String deliveryDateFrom, String deliveryDateTo, OrderType orderType, Optional<PurchaseOrderType> purchaseOrderType) throws ValidationException, NoPurchaseOrderFoundException {
        Page<PurchaseOrderWrapper> pagePurchaseOrder = null;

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
        pagePurchaseOrder = purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(productId, deliveryFromDate, deliveryToDate, orderType, purchaseOrderType, pageable);

        if (pagePurchaseOrder == null || isEmpty(pagePurchaseOrder.getContent())) {
            throw new NoPurchaseOrderFoundException(NO_ORDER_FOUND_MESSAGE);
        }
        return pagePurchaseOrder;
    }

    @Override
    public Page<PurchaseOrder> getPurchaseOrderByInitialOrderRefs(final Pageable pageable, InitialOrderRefs initialOrderRefs) {
        final Page<PurchaseOrder> poList = purchaseOrderRepository.findByInitialOrderRefIn(pageable, initialOrderRefs.getInitialOrderRefs());
        if (poList == null || isEmpty(poList.getContent())) {
            throw new NoPurchaseOrderFoundException(NO_ORDER_FOUND_MESSAGE);
        }
        return poList;
    }

    @Override
    public Page<PurchaseOrder> getPurchaseOrderByOrderNumbers(Pageable pageable, OrderNumbers orderNumbers) {
        final Page<PurchaseOrder> poList = purchaseOrderRepository.findByOrderNumberIn(pageable, orderNumbers.getOrderNumbers());
        if (poList == null || isEmpty(poList.getContent())) {
            throw new NoPurchaseOrderFoundException(NO_ORDER_FOUND_MESSAGE);
        }
        return poList;
    }


    private LocalDate dateParser(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.parse(date, formatter);
    }

}


