package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ChangeIndicator {

    CHANGE("Change"),
    CREATE("Create"),
    NOT_DEFINED("NotDefined"),
    DELETE("Delete");

    private final String value;

    private static final Map<String, ChangeIndicator> CONSTANTS = new HashMap<>();

    static {
        for (ChangeIndicator c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private ChangeIndicator(String value) {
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
    public static ChangeIndicator fromValue(String value) {
        ChangeIndicator constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}

