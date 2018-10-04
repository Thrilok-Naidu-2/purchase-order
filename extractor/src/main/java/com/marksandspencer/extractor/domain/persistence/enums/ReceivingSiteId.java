package com.marksandspencer.extractor.domain.persistence.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ReceivingSiteId {

	LOCATION("Location"),
	CUSTOMER("Customer"),
	NOT_DEFINED("NotDefined");
	private final String value;
	private static final Map<String, ReceivingSiteId> CONSTANTS = new HashMap<String, ReceivingSiteId>();

	static {
		for (ReceivingSiteId c: values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	private ReceivingSiteId(String value) {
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
	public static ReceivingSiteId fromValue(String value) {
		ReceivingSiteId constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException(value);
		} else {
			return constant;
		}
	}

}

