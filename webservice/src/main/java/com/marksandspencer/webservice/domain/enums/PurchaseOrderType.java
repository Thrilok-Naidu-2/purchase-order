package com.marksandspencer.webservice.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PurchaseOrderType {

    ZI02,
    ZI03,
    ZP1,
    ZP2,
    ZP3,
    ZP4,
    ZP5,
    ZP8,
    ZP9,
    ZP10,
    ZP11,
    ZP12,
    ZP13,
    ZP14,
    ZP23,
    ZS01,
    ZS08,
    ZS11,
    ZS12,
    ZS13,
    ZS14,
    ZS16,
    ZS19,
    ZS21;

    @JsonCreator
    public static PurchaseOrderType fromValue(String value) {
        return valueOf(value.trim());
    }

}
