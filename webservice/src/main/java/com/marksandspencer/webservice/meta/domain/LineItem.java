package com.marksandspencer.webservice.meta.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.webservice.domain.enums.BoxHandingInd;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.KnittedWoven;
import com.marksandspencer.webservice.meta.domain.enums.KnittedWoven;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"lineItemId",
		"changeIndicator",
		"productId",
		"legacyProductId",
		"recStorageLocation",
		"ultimateReceivingSite",
		"ultRecSapSiteCode",
		"lineItemRefNumber",
		"totalQuantity",
		"wholesaleQuantity",
		"cmQuantity",
		"orderUnit",
		"quantityPerOrderUnit",
		"netweight",
		"unitsOfWeight",
		"season",
		"year",
		"deliveryDateTime",
		"contractID",
		"contractLineItem",
		"dispatchPriority",
		"allocationDateTime",
		"boxHandingInd",
		"updateReason",
		"knittedWoven",
		"bestBeforeDate",
		"customerOrder"})

public class LineItem {

	@JsonProperty("lineItemId")
	@JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/POSEX")
	private String lineItemId;

	@JsonProperty("changeIndicator")
	@JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/ACTION. If 001 the map to Create, if 002 map to Change, if 003 map to Delete")
	private ChangeIndicator changeIndicator;

	@JsonProperty("productId")
	@JsonPropertyDescription("unique ID of the product. Mapped from E1EDP19/IDTNR where QUALF='001'")
	private String productId;

	@JsonProperty("legacyProductId")
	@JsonPropertyDescription("unique ID of the UPC. Mapped from E1EDP19/IDTNR where QUALF='003' ")
	private String legacyProductId;

	@JsonProperty("recStorageLocation")
	@JsonPropertyDescription("Receiving storage location. Mapped from E1EDP01/LGORT")
	private String recStorageLocation;

	@JsonProperty("ultimateReceivingSite")
	@JsonPropertyDescription("GLN of final destination mapped from E1EDP01/WERKS and converted to GLN")
	private String ultimateReceivingSite;

	@JsonProperty("ultRecSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications mapped from E1EDP01/WERKS")
	private String ultRecSapSiteCode;

	@JsonProperty("lineItemRefNumber")
	@JsonPropertyDescription("this is an reference to the line item in the initial order. For JDA E1EDP01/Z1PR_GM_E1EDP01/ZZ_WORKL_NUM what about other apps - why not PO2 ZIELE")
	private String lineItemRefNumber;

	@JsonProperty("totalQuantity")
	@JsonPropertyDescription("total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
	private String totalQuantity;

	@JsonProperty("wholesaleQuantity")
	@JsonPropertyDescription("amount of quantity apportioned to wholesale. Only relevant in some POs destined to mainchain. No validation as SAP assumes the initial allocation system does that validation. mapped from E1EDP01/E1EDP20/WMENG")
	private String wholesaleQuantity;

	@JsonProperty("cmQuantity")
	@JsonPropertyDescription("amount of quantity apportioned to centrally managed (main chain). Only relevant in some POs destined to mainchain. No validation as SAP assumes the initial allocation system does that validation. mapped from E1EDP01/E1EDP20/AMENG")
	private String cmQuantity;

	@JsonProperty("orderUnit")
	@JsonPropertyDescription("packID of the product ordered (or EA for each).  Mapping  E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just  E1EDP19/IDTNR where QUALF='001' ")
	private String orderUnit;

	@JsonProperty("quantityPerOrderUnit")
	@JsonPropertyDescription("quantity of the product in the order unit. Equivalent to E1EDP01/Z1PR_E1EDP01_001/ZZ_UMREZ - needs to be there based on UoM not UPT")
	private String quantityPerOrderUnit;

	@JsonProperty("netweight")
	@JsonPropertyDescription("net weight of product. E1EDP01/NTGEW")
	private String netweight;

	@JsonProperty("unitsOfWeight")
	@JsonPropertyDescription("net weight of product. E1EDP01/GEWEI")
	private String unitsOfWeight;

	@JsonProperty("season")
	@JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Map  from E1EDP01/Z1PR_E1EDP01_001/ZZ_SAISON, where SP = SpringSummer, AU = AutumnWinter")
	private String season;

	@JsonProperty("year")
	@JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_E1EDP01_001/ZZ_SAISJ")
	private String year;

	@JsonProperty("deliveryDateTime")
	@JsonPropertyDescription("This gives provision to define a definite date for a line, if it is scheduled and must be delivered on a certain date")
	private Date deliveryDateTime;

	@JsonProperty("contractID")
	@JsonPropertyDescription("contract number for which conditions are derived from. doesn't this use E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='006'")
	private String contractID;

	@JsonProperty("contractLineItem")
	@JsonPropertyDescription("line item within contract. doesn't this use E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='006'")
	private String contractLineItem;

	@JsonProperty("dispatchPriority")
	@JsonPropertyDescription("Priority of dispatch")
	private String dispatchPriority;

	@JsonProperty("allocationDateTime")
	@JsonPropertyDescription("expected dispatch time from sending location")
	private Date allocationDateTime;

	@JsonProperty("boxHandingInd")
	@JsonPropertyDescription("for C&H and indicates if product should be dispatched as boxed o hanging. Z001= Boxed, Z002= Hanging, Z003 = FreightBoxStandardHanging, Z004 = StandardBoxDisplayHanging, Z005 = Foods.")
	private BoxHandingInd boxHandingInd;

	@JsonProperty("updateReason")
	@JsonPropertyDescription("reason for order change, this includes the status")
	private String updateReason;

	@JsonProperty("knittedWoven")
	@JsonPropertyDescription("whether the product is knitted or woven. TECH Debt, as this is a product attribute. K = Kniited, W = Woven")
	private KnittedWoven knittedWoven;

	@JsonProperty("bestBeforeDate")
	@JsonPropertyDescription("This gives provision to define a ")
	private Date bestBeforeDate;

	@JsonProperty("customerOrder")
	@JsonPropertyDescription("used for any customer order specific information - e.g. text on a birthday cake")
	private CustomerOrder customerOrder;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	public String getLineItemId() {
		return lineItemId;
	}

	public void setLineItemId(String lineItemId) {
		this.lineItemId = lineItemId;
	}

	public ChangeIndicator getChangeIndicator() {
		return changeIndicator;
	}

	public void setChangeIndicator(ChangeIndicator changeIndicator) {
		this.changeIndicator = changeIndicator;
	}

	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public String getLegacyProductId() {
		return legacyProductId;
	}

	public void setLegacyProductId(String legacyProductId) {
		this.legacyProductId = legacyProductId;
	}

	public String getRecStorageLocation() {
		return recStorageLocation;
	}

	public void setRecStorageLocation(String recStorageLocation) {
		this.recStorageLocation = recStorageLocation;
	}

	public String getUltimateReceivingSite() {
		return ultimateReceivingSite;
	}

	public void setUltimateReceivingSite(String ultimateReceivingSite) {
		this.ultimateReceivingSite = ultimateReceivingSite;
	}

	public String getUltRecSapSiteCode() {
		return ultRecSapSiteCode;
	}

	public void setUltRecSapSiteCode(String ultRecSapSiteCode) {
		this.ultRecSapSiteCode = ultRecSapSiteCode;
	}

	public String getLineItemRefNumber() {
		return lineItemRefNumber;
	}

	public void setLineItemRefNumber(String lineItemRefNumber) {
		this.lineItemRefNumber = lineItemRefNumber;
	}

	public String getTotalQuantity() {
		return totalQuantity;
	}

	public void setTotalQuantity(String totalQuantity) {
		this.totalQuantity = totalQuantity;
	}

	public String getWholesaleQuantity() {
		return wholesaleQuantity;
	}

	public void setWholesaleQuantity(String wholesaleQuantity) {
		this.wholesaleQuantity = wholesaleQuantity;
	}

	public String getCmQuantity() {
		return cmQuantity;
	}

	public void setCmQuantity(String cmQuantity) {
		this.cmQuantity = cmQuantity;
	}

	public String getOrderUnit() {
		return orderUnit;
	}

	public void setOrderUnit(String orderUnit) {
		this.orderUnit = orderUnit;
	}

	public String getQuantityPerOrderUnit() {
		return quantityPerOrderUnit;
	}

	public void setQuantityPerOrderUnit(String quantityPerOrderUnit) {
		this.quantityPerOrderUnit = quantityPerOrderUnit;
	}

	public String getNetweight() {
		return netweight;
	}

	public void setNetweight(String netweight) {
		this.netweight = netweight;
	}

	public String getUnitsOfWeight() {
		return unitsOfWeight;
	}

	public void setUnitsOfWeight(String unitsOfWeight) {
		this.unitsOfWeight = unitsOfWeight;
	}

	public String getSeason() {
		return season;
	}

	public void setSeason(String season) {
		this.season = season;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public Date getDeliveryDateTime() {
		return deliveryDateTime;
	}

	public void setDeliveryDateTime(Date deliveryDateTime) {
		this.deliveryDateTime = deliveryDateTime;
	}

	public String getContractID() {
		return contractID;
	}

	public void setContractID(String contractID) {
		this.contractID = contractID;
	}

	public String getContractLineItem() {
		return contractLineItem;
	}

	public void setContractLineItem(String contractLineItem) {
		this.contractLineItem = contractLineItem;
	}

	public String getDispatchPriority() {
		return dispatchPriority;
	}

	public void setDispatchPriority(String dispatchPriority) {
		this.dispatchPriority = dispatchPriority;
	}

	public Date getAllocationDateTime() {
		return allocationDateTime;
	}

	public void setAllocationDateTime(Date allocationDateTime) {
		this.allocationDateTime = allocationDateTime;
	}

	public BoxHandingInd getBoxHandingInd() {
		return boxHandingInd;
	}

	public void setBoxHandingInd(BoxHandingInd boxHandingInd) {
		this.boxHandingInd = boxHandingInd;
	}

	public String getUpdateReason() {
		return updateReason;
	}

	public void setUpdateReason(String updateReason) {
		this.updateReason = updateReason;
	}

	public KnittedWoven getKnittedWoven() {
		return knittedWoven;
	}

	public void setKnittedWoven(KnittedWoven knittedWoven) {
		this.knittedWoven = knittedWoven;
	}

	public Date getBestBeforeDate() {
		return bestBeforeDate;
	}

	public void setBestBeforeDate(Date bestBeforeDate) {
		this.bestBeforeDate = bestBeforeDate;
	}

	public CustomerOrder getCustomerOrder() {
		return customerOrder;
	}

	public void setCustomerOrder(CustomerOrder customerOrder) {
		this.customerOrder = customerOrder;
	}

	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

}
