package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MsgType {

    NOT_DEFINED("NotDefined"),
    CREATE("Create"),
    CHANGE("Change"),
    CANCELLED("Cancelled");

    private final String value;

    private static final Map<String, MsgType> CONSTANTS = new HashMap<>();

    static {
        for (MsgType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private MsgType(String value) {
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
    public static MsgType fromValue(String value) {
        MsgType constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}
