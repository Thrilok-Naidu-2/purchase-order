package com.marksandspencer.webservice.service.impl;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;
import com.marksandspencer.webservice.service.PurchaseOrderService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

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
    public Page<PurchaseOrderList> getPurchaseOrderListings(final Pageable pageable) {
        final Page<PurchaseOrder> pageProduct = purchaseOrderRepository.findAll(pageable);
        return pageProduct.map(this::getPurchaseOrderListingFromPurchaseOrder);
    }

    private PurchaseOrderList getPurchaseOrderListingFromPurchaseOrder(PurchaseOrder purchaseOrder) {
        PurchaseOrderList purchaseOrderlisting = new PurchaseOrderList(purchaseOrder.getOrderNumber(), purchaseOrder.getOrderType(), purchaseOrder.getMsgType(), purchaseOrder.getSendingLocationType(), purchaseOrder.getSendingLocation(), purchaseOrder.getPurchDept(),
                purchaseOrder.getTimestamp(), purchaseOrder.getInitialOrderRef(), purchaseOrder.getInitialOrderDate(), purchaseOrder.getReceivingSiteId(), purchaseOrder.getReceivingSite(), purchaseOrder.getRequestedDeliveryDate(), purchaseOrder.getOrderingPartyId(), purchaseOrder.getLineItems());
        return purchaseOrderlisting;
    }


}


