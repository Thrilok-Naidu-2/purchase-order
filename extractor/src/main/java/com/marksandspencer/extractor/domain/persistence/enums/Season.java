package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Season {

    SPRING_SUMMER("SpringSummer"),
    AUTUMN_WINTER("AutumnWinter"),
    AUTUMNS_WINTER("AutumnsWinter");

    private final String value;

    private static final Map<String, Season> CONSTANTS = new HashMap<>();

    static {
        for (Season c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    Season(String value) {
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
    public static Season fromValue(String value) {
        Season constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

}
