package com.marksandspencer.webservice.service;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.request.OrderNumbers;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PurchaseOrderService {

    List<PurchaseOrder> getPurchaseOrderByInitialOrderRef(String initialOrderRef);

    Page<PurchaseOrderWrapper> getPurchaseOrderListingsByDate(String productId, final Pageable pageable, final String deliveryDateFrom, String deliveryDateTo, OrderType orderType);

    Page<PurchaseOrder> getPurchaseOrderByInitialOrderRefs(final Pageable pageable, InitialOrderRefs initialOrderRefs);

    Page<PurchaseOrder> getPurchaseOrderByOrderNumbers(Pageable pageable, OrderNumbers orderNumbers);
}
