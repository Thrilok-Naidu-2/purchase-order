package com.marksandspencer.webservice.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

public class PurchaseOrderNumberListWrapper {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "purchaseOrderNumbers"
            })


    @JsonProperty("purchaseOrderNumbers")
    private List<String> purchaseOrderNumbers;

    public List<String> getPurchaseOrderNumbers() {
        return purchaseOrderNumbers;
    }

}