package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum BusinessUnit {

    C_AND_H("CnH"),
    FOODS("Foods"),
    NOT_DEFINED("NotDefined");

    private final String value;

    private static final Map<String, BusinessUnit> CONSTANTS = new HashMap<>();

    static {
        for (BusinessUnit c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    private BusinessUnit(String value) {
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
    public static BusinessUnit fromValue(String value) {
        return Optional.ofNullable(CONSTANTS.get(value)).orElseThrow(() -> new IllegalArgumentException(value));
    }

}
