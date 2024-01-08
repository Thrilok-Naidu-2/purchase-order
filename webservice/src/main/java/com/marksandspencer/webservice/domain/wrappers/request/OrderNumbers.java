package com.marksandspencer.webservice.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderNumbers {

    private List<String> orderIds;

    public List<String> getOrderNumbers() {
        return orderIds;
    }

    public void setOrderNumbers(List<String> orderNumbers) {
        this.orderIds = orderNumbers;
    }
}
