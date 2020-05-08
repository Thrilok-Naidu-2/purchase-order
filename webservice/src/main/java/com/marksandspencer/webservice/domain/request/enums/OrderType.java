package com.marksandspencer.webservice.domain.request.enums;

public enum OrderType {

	PURCHASE_ORDER("PURCHASE_ORDER"),
	STO("STO");

	private String orderType;

	OrderType(String orderType) {
		this.orderType = orderType;
	}

	public String getOrderType() {
		return this.orderType;
	}

}
