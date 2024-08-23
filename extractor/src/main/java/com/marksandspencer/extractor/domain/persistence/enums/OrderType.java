package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum OrderType {

    PURCHASE_ORDER("PurchaseOrder"),
    STO("STO"),
    NOT_DEFINED("NotDefined");

    private final String value;

    private static final Map<String, OrderType> CONSTANTS = new HashMap<>();

    static {
        for (OrderType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private OrderType(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }

    @JsonCreator
    public static OrderType fromValue(String value) {
        OrderType constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}
