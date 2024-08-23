package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ReceivingLocationType {

    LOCATION("Location"),
    CUSTOMER("Customer"),
    NOT_DEFINED("NotDefined");

    private final String value;

    private static final Map<String, ReceivingLocationType> CONSTANTS = new HashMap<>();

    static {
        for (ReceivingLocationType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    ReceivingLocationType(String value) {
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
    public static ReceivingLocationType fromValue(String value) {
        ReceivingLocationType constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}


