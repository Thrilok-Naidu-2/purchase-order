package com.marksandspencer.extractor.domain.persistence.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum BoxHandingInd {

	STANDARD_BOX_DISPLAY_HANGING("StandardBoxDisplayHanging"),
	FREIGHT_BOX_STANDARD_HANGING("FreightBoxStandardHanging"),
	BOXED("Boxed"),
	HANGING("Hanging"),
	NOT_DEFINED("NotDefined"),
	FOODS("Foods");

	private final String value;

	private static final Map<String, BoxHandingInd> CONSTANTS = new HashMap<String, BoxHandingInd>();

	static {
		for (BoxHandingInd c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	private BoxHandingInd(String value) {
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
	public static BoxHandingInd fromValue(String value) {
		BoxHandingInd constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException(value);
		} else {
			return constant;
		}
	}

}