package com.marksandspencer.webservice.domain.request.enums;

public enum OrderType {

    PurchaseOrder("PURCHASE_ORDER"),
    STO("STO");

    private String value;

    OrderType(String orderType) {
        this.value = orderType;
    }

    public String getOrderType() {
        return this.value;
    }

}
