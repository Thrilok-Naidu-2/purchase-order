package com.marksandspencer.webservice.domain.wrappers.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;


@JsonInclude(JsonInclude.Include.NON_NULL)


@JsonRootName(value = "purchaseOrders")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("purchaseOrders")
/*
This wrapper is used for /details  & /details/ordernumber endpoints.
 */
public class PurchaseOrderDetailsListingWrapper {



    @JsonProperty("purchaseOrders")
    private PurchaseOrderListingWrapper purchaseOrders;

    public PurchaseOrderDetailsListingWrapper() {
    }

    public PurchaseOrderDetailsListingWrapper(PurchaseOrderListingWrapper purchaseOrders) {
        this.purchaseOrders = purchaseOrders;
    }

    public PurchaseOrderListingWrapper getPurchaseOrders() {
        return purchaseOrders;
    }

    public void setPurchaseOrders(PurchaseOrderListingWrapper purchaseOrders) {
        this.purchaseOrders = purchaseOrders;
    }

    @Override
    public String toString() {
        return "PurchaseOrderDetailsListingWrapper{"
                + "purchaseOrders="
                + purchaseOrders
                + '}';
    }
}
