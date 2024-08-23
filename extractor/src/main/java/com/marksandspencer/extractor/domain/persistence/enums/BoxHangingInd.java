package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum BoxHangingInd {

    STANDARD_BOX_DISPLAY_HANGING("StandardBoxDisplayHanging"),
    FREIGHT_BOX_STANDARD_HANGING("FreightBoxStandardHanging"),
    BOXED("Boxed"),
    HANGING("Hanging"),
    NOT_DEFINED("NotDefined"),
    FOODS("Foods");

    private final String value;

    private static final Map<String, BoxHangingInd> CONSTANTS = new HashMap<>();

    static {
        for (BoxHangingInd c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    BoxHangingInd(String value) {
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
    public static BoxHangingInd fromValue(String value) {
        BoxHangingInd constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}