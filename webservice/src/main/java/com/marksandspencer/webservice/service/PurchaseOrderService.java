package com.marksandspencer.webservice.service;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PurchaseOrderService {

    List<PurchaseOrder> getPurchaseOrderByInitialOrderRef(String initialOrderRef);

    Page<PurchaseOrder> getPurchaseOrderByProductId(final String productId);

    Page<PurchaseOrderList> getPurchaseOrderListings(final Pageable pageable);

    Page<PurchaseOrderList> getPurchaseOrderListingsByDate(String productId, final Pageable pageable, final String updatedFromDate, String updatedToDate);


}
