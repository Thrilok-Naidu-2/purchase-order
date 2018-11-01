package com.marksandspencer.webservice.domain.wrappers.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.webservice.domain.PurchaseOrderDetails;

import java.util.List;

@JsonRootName(value = "purchaseOrders")
public class PurchaseOrderDetailsListWrapper {

    @JsonProperty("purchaseOrders")
    private List<PurchaseOrderDetails> purchaseOrders;

    public PurchaseOrderDetailsListWrapper(List<PurchaseOrderDetails> purchaseOrders) {
        this.purchaseOrders = purchaseOrders;
    }

    public List<PurchaseOrderDetails> getPurchaseOrders() {
        return purchaseOrders;
    }

    @Override
    public String toString() {
        return "PurchaseOrderDetailsListWrapper{"
                + "purchaseOrders="
                + purchaseOrders
                + '}';
    }

}
