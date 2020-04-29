package com.marksandspencer.webservice.repository;

import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;


public interface PurchaseOrderRepositorySearch {

    Page<PurchaseOrderWrapper> listPurchaseOrdersByProductIdOrderTypeAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, OrderType orderType, Optional<PurchaseOrderType> purchaseOrderType, final Pageable pageable);
}
