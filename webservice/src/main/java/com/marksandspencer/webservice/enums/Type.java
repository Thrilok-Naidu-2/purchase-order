package com.marksandspencer.webservice.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Type {

    E_RECEIPTS("eReceipts");

    private String value;

    private static final Map<String, Type> CONSTANTS = new HashMap<>();

    static {
        for (Type c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    Type(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of Type types to the enum.
     *
     * @param value string name of the Type
     * @return enum matching the Type type
     */
    @JsonCreator
    public static Type fromValue(final String value) {
        final Type constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }
}
