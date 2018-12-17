
package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.persistence.enums.BoxHangingInd;
import com.marksandspencer.extractor.domain.persistence.enums.ChangeIndicator;
import com.marksandspencer.extractor.domain.persistence.enums.Season;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"lineItemId",
		"changeIndicator",
		"productId",
		"legacyProductId",
		"recStorageLocation",
		"ultimateReceivingLocationId",
		"ultRecSapCode",
		"lineItemRefNumber",
		"totalQuantity",
		"orderUnit",
		"quantityPerOrderUnit",
		"netweight",
		"unitsOfWeight",
		"season",
		"year",
		"contractID",
		"contractLineItem",
		"dispatchPriority",
		"boxHangingInd",
		"updateReason",
		"customerOrder" })
public class LineItem {

	@JsonProperty("lineItemId")
	@JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/POSEX")
	@NotNull
	private String lineItemId;

	@JsonProperty("changeIndicator")
	@JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/ACTION. If 001 the map to Create, if 002 map to Change, if 003 map to Delete")
	@NotNull
	private ChangeIndicator changeIndicator;

	@JsonProperty("productId")
	@JsonPropertyDescription("unique ID of the product. Mapped from E1EDP19/IDTNR where QUALF='001'")
	@NotNull
	private String productId;

	@JsonProperty("legacyProductId")
	@JsonPropertyDescription("unique ID of the UPC. Mapped from E1EDP19/IDTNR where QUALF='003' ")
	private String legacyProductId;

	@JsonProperty("recStorageLocation")
	@JsonPropertyDescription("Receiving storage location. Mapped from E1EDP01/LGORT")
	private String recStorageLocation;

	@JsonProperty("ultimateReceivingLocationId")
	@JsonPropertyDescription("GLN of final destination mapped from E1EDP01/WERKS and converted to GLN. ")
	@Size(min = 13, max = 13)
	@NotNull
	private String ultimateReceivingLocationId;

	@JsonProperty("ultRecSapCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications mapped from E1EDP01/WERKS")
	@Size(max = 4)
	private String ultRecSapCode;

	@JsonProperty("lineItemRefNumber")
	@JsonPropertyDescription("this is an reference to the line item in the initial order request. ")
	private String lineItemRefNumber;

	@JsonProperty("totalQuantity")
	@JsonPropertyDescription("total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
	@NotNull
	private String totalQuantity;

	@JsonProperty("orderUnit")
	@JsonPropertyDescription("packID of the product ordered (or EA for each).  Mapping  E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just  map the base UoM ")
	@NotNull
	private String orderUnit;

	@JsonProperty("quantityPerOrderUnit")
	@JsonPropertyDescription("quantity of the product in the order unit - i.e. number of eaches in a pack. Equivalent to conversation factor - map the value of (UoMToBaseUoMNominator divided by UoMToBaseUoMDenumerator")
	@NotNull
	private String quantityPerOrderUnit;

	@JsonProperty("netweight")
	@JsonPropertyDescription("net weight of product. E1EDP01/NTGEW")
	private String netweight;

	@JsonProperty("unitsOfWeight")
	@JsonPropertyDescription("net weight of product. E1EDP01/GEWEI")
	private String unitsOfWeight;

	@JsonProperty("season")
	@JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
	private Season season;

	@JsonProperty("year")
	@JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
	private String year;

	@JsonProperty("contractID")
	@JsonPropertyDescription("contract number for which conditions are derived from. Map from E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='005'")
	private String contractID;

	@JsonProperty("contractLineItem")
	@JsonPropertyDescription("line item within contract. doesn't this use Map from E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='005'")
	private String contractLineItem;

	@JsonProperty("dispatchPriority")
	@JsonPropertyDescription("Priority of dispatch. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZDESP_PRTY")
	private String dispatchPriority;

	@JsonProperty("boxHangingInd")
	@JsonPropertyDescription("for C&H and indicates if product should be dispatched as boxed or hanging.")
	private BoxHangingInd boxHangingInd;

	@JsonProperty("updateReason")
	@JsonPropertyDescription("reason for order change, this includes the status. Map  from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_REASON")
	private String updateReason;

	@JsonProperty("customerOrder")
	@JsonPropertyDescription("used for any customer order specific information - e.g. text on a birthday cake")
	@Valid
	private CustomerOrder customerOrder;

	@JsonProperty("lineItemId")
	public String getLineItemId() {
		return lineItemId;
	}

	@JsonProperty("lineItemId")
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

	public String getUltimateReceivingLocationId() {
		return ultimateReceivingLocationId;
	}

	public void setUltimateReceivingLocationId(String ultimateReceivingLocationId) {
		this.ultimateReceivingLocationId = ultimateReceivingLocationId;
	}

	public String getUltRecSapCode() {
		return ultRecSapCode;
	}

	public void setUltRecSapCode(String ultRecSapCode) {
		this.ultRecSapCode = ultRecSapCode;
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

	public Season getSeason() {
		return season;
	}

	public void setSeason(Season season) {
		this.season = season;
	}

	/**
	 * The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR
	 */
	@JsonProperty("year")
	public String getYear() {
		return year;
	}

	/**
	 * The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR
	 */
	@JsonProperty("year")
	public void setYear(String year) {
		this.year = year;
	}

	/**
	 * contract number for which conditions are derived from. Map from E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='005'
	 */
	@JsonProperty("contractID")
	public String getContractID() {
		return contractID;
	}

	/**
	 * contract number for which conditions are derived from. Map from E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='005'
	 */
	@JsonProperty("contractID")
	public void setContractID(String contractID) {
		this.contractID = contractID;
	}

	/**
	 * line item within contract. doesn't this use Map from E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='005'
	 */
	@JsonProperty("contractLineItem")
	public String getContractLineItem() {
		return contractLineItem;
	}

	/**
	 * line item within contract. doesn't this use Map from E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='005'
	 */
	@JsonProperty("contractLineItem")
	public void setContractLineItem(String contractLineItem) {
		this.contractLineItem = contractLineItem;
	}

	/**
	 * Priority of dispatch. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZDESP_PRTY
	 */
	@JsonProperty("dispatchPriority")
	public String getDispatchPriority() {
		return dispatchPriority;
	}

	/**
	 * Priority of dispatch. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZDESP_PRTY
	 */
	@JsonProperty("dispatchPriority")
	public void setDispatchPriority(String dispatchPriority) {
		this.dispatchPriority = dispatchPriority;
	}

	/**
	 * for C&H and indicates if product should be dispatched as boxed or hanging. Potentially TECH Debt depending on whether the product is defined by boxed/hanging or this is a type of transport in the PO (currently it is both)  Z001= Boxed, Z002= Hanging, Z003 = FreightBoxStandardHanging, Z004 = StandardBoxDisplayHanging, Z005 = Foods. Mapped from E1EDP01/E1EDP19/Z1PR_GM_E1EDP19/ZZ_GM_BH_IND where E1EDP19/QUALF='001'
	 */
	public BoxHangingInd getBoxHangingInd() {
		return boxHangingInd;
	}


	public void setBoxHangingInd(BoxHangingInd boxHangingInd) {
		this.boxHangingInd = boxHangingInd;
	}

	/**
	 * reason for order change, this includes the status. Map  from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_REASON
	 */
	@JsonProperty("updateReason")
	public String getUpdateReason() {
		return updateReason;
	}

	/**
	 * reason for order change, this includes the status. Map  from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_REASON
	 */
	@JsonProperty("updateReason")
	public void setUpdateReason(String updateReason) {
		this.updateReason = updateReason;
	}

	/**
	 * used for any customer order specific information - e.g. text on a birthday cake
	 */
	@JsonProperty("customerOrder")
	public CustomerOrder getCustomerOrder() {
		return customerOrder;
	}

	/**
	 * used for any customer order specific information - e.g. text on a birthday cake
	 */
	@JsonProperty("customerOrder")
	public void setCustomerOrder(CustomerOrder customerOrder) {
		this.customerOrder = customerOrder;
	}


}
