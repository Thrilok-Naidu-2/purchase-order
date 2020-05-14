package com.marksandspencer.webservice.domain.request.enums;

public enum OrderType {

	PURCHASE_ORDER("PURCHASE_ORDER"),
	STO("STO");

	private String value;

	OrderType(String orderType) {
		this.value = orderType;
	}

	public String getOrderType() {
		return this.value;
	}

}
