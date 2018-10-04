package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum KnittedWoven {

	KNITTED("Knitted"),
	WOVEN("Woven"),
	NOT_DEFINED("NotDefined");
	private final String value;
	private static final Map<String, KnittedWoven> CONSTANTS = new HashMap<String, KnittedWoven>();

	static {
		for (KnittedWoven c: values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	private KnittedWoven(String value) {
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
	public static KnittedWoven fromValue(String value) {
		KnittedWoven constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException(value);
		} else {
			return constant;
		}
	}

}