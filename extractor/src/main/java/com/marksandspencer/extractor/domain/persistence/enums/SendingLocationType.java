package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum SendingLocationType {

    LOCATION("Location"),
    SUPPLIER("Supplier"),
    NOT_DEFINED("NotDefined");
    private final String value;
    private static final Map<String, SendingLocationType> CONSTANTS = new HashMap<>();

    static {
        for (SendingLocationType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private SendingLocationType(String value) {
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
    public static SendingLocationType fromValue(String value) {
        SendingLocationType constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}
