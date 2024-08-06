package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ShippingMethod {

    SEA("Sea"),
    RAIL("Rail"),
    ROAD("Road"),
    AIR("Air"),
    SEA_AIR("SeaAir"),
    NOT_DEFINED("NotDefined");
    private final String value;
    private static final Map<String, ShippingMethod> CONSTANTS = new HashMap<>();

    static {
        for (ShippingMethod c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private ShippingMethod(String value) {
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
    public static ShippingMethod fromValue(String value) {
        ShippingMethod constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}
