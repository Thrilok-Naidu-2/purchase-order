package com.marksandspencer.webservice.repository;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;


public interface PurchaseOrderRepositorySearch {

    Page<PurchaseOrderWrapper> listPurchaseOrdersByProductIdAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, final Pageable pageable);

}
