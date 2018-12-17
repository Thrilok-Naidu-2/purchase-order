package com.marksandspencer.webservice.repository;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;


public interface PurchaseOrderRepositorySearch {

    Page<PurchaseOrder> listPurchaseOrdersByProductIdAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, final Pageable pageable);

}
