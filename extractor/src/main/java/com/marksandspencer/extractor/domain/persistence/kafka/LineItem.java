package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.persistence.enums.BoxHandingInd;
import com.marksandspencer.extractor.domain.persistence.enums.ChangeIndicator;
import com.marksandspencer.extractor.domain.persistence.enums.KnittedWoven;
import com.marksandspencer.extractor.domain.persistence.enums.Season;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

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
		"ultimateReceivingSite",
		"ultRecSapSiteCode",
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
		"boxHandingInd",
		"updateReason",
		"knittedWoven",
		"customerOrder"})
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

	@JsonProperty("ultimateReceivingSite")
	@JsonPropertyDescription("GLN of final destination mapped from E1EDP01/WERKS and converted to GLN. If the ultimate destination is the same as the Reeiving Site this doesn't need to be filled")
	@Size(min = 13, max = 13)
	private String ultimateReceivingSite;

	@JsonProperty("ultRecSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications mapped from E1EDP01/WERKS")
	@Size(max = 4)
	private String ultRecSapSiteCode;

	@JsonProperty("lineItemRefNumber")
	@JsonPropertyDescription("this is an reference to the line item in the initial order. ")
	private String lineItemRefNumber;

	@JsonProperty("totalQuantity")
	@JsonPropertyDescription("total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
	@NotNull
	private String totalQuantity;

	@JsonProperty("orderUnit")
	@JsonPropertyDescription("packID of the product ordered (or EA for each). Mapping E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just map the base UoM ")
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
	@JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Map from E1EDP01/Z1PR_E1EDP01_001/ZZ_SAISON, where SP = SpringSummer, AU = AutumnWinter")
	private Season season;

	@JsonProperty("year")
	@JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_E1EDP01_001/ZZ_SAISJ")
	private String year;

	@JsonProperty("contractID")
	@JsonPropertyDescription("contract number for which conditions are derived from. doesn't this use E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='006'")
	private String contractID;

	@JsonProperty("contractLineItem")
	@JsonPropertyDescription("line item within contract. doesn't this use E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='006'")
	private String contractLineItem;

	@JsonProperty("dispatchPriority")
	@JsonPropertyDescription("Priority of dispatch")
	private String dispatchPriority;

	@JsonProperty("boxHandingInd")
	@JsonPropertyDescription("for C&H and indicates if product should be dispatched as boxed o hanging.")
	private BoxHandingInd boxHandingInd;

	@JsonProperty("updateReason")
	@JsonPropertyDescription("reason for order change, this includes the status")
	private String updateReason;

	@JsonProperty("knittedWoven")
	@JsonPropertyDescription("whether the product is knitted or woven. TECH Debt, as this is a product attribute. K = Kniited, W = Woven")
	private KnittedWoven knittedWoven;

	@JsonProperty("customerOrder")
	@JsonPropertyDescription("used for any customer order specific information - e.g. text on a birthday cake")
	@Valid
	private CustomerOrder customerOrder;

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

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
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

	public CustomerOrder getCustomerOrder() {
		return customerOrder;
	}

	public void setCustomerOrder(CustomerOrder customerOrder) {
		this.customerOrder = customerOrder;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("lineItemId", lineItemId)
				.append("changeIndicator", changeIndicator)
				.append("productId", productId)
				.append("legacyProductId", legacyProductId)
				.append("recStorageLocation", recStorageLocation)
				.append("ultimateReceivingSite", ultimateReceivingSite)
				.append("ultRecSapSiteCode", ultRecSapSiteCode)
				.append("lineItemRefNumber", lineItemRefNumber)
				.append("totalQuantity", totalQuantity)
				.append("orderUnit", orderUnit)
				.append("quantityPerOrderUnit", quantityPerOrderUnit)
				.append("netweight", netweight)
				.append("unitsOfWeight", unitsOfWeight)
				.append("season", season)
				.append("year", year)
				.append("contractID", contractID)
				.append("contractLineItem", contractLineItem)
				.append("dispatchPriority", dispatchPriority)
				.append("boxHandingInd", boxHandingInd)
				.append("updateReason", updateReason)
				.append("knittedWoven", knittedWoven)
				.append("customerOrder", customerOrder)
				.toString();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final LineItem lineItem = (LineItem) o;

		return new EqualsBuilder()
				.append(lineItemId, lineItem.lineItemId)
				.append(changeIndicator, lineItem.changeIndicator)
				.append(productId, lineItem.productId)
				.append(legacyProductId, lineItem.legacyProductId)
				.append(recStorageLocation, lineItem.recStorageLocation)
				.append(ultimateReceivingSite, lineItem.ultimateReceivingSite)
				.append(ultRecSapSiteCode, lineItem.ultRecSapSiteCode)
				.append(lineItemRefNumber, lineItem.lineItemRefNumber)
				.append(totalQuantity, lineItem.totalQuantity)
				.append(orderUnit, lineItem.orderUnit)
				.append(quantityPerOrderUnit, lineItem.quantityPerOrderUnit)
				.append(netweight, lineItem.netweight)
				.append(unitsOfWeight, lineItem.unitsOfWeight)
				.append(season, lineItem.season)
				.append(year, lineItem.year)
				.append(contractID, lineItem.contractID)
				.append(contractLineItem, lineItem.contractLineItem)
				.append(dispatchPriority, lineItem.dispatchPriority)
				.append(boxHandingInd, lineItem.boxHandingInd)
				.append(updateReason, lineItem.updateReason)
				.append(knittedWoven, lineItem.knittedWoven)
				.append(customerOrder, lineItem.customerOrder)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(lineItemId)
				.append(changeIndicator)
				.append(productId)
				.append(legacyProductId)
				.append(recStorageLocation)
				.append(ultimateReceivingSite)
				.append(ultRecSapSiteCode)
				.append(lineItemRefNumber)
				.append(totalQuantity)
				.append(orderUnit)
				.append(quantityPerOrderUnit)
				.append(netweight)
				.append(unitsOfWeight)
				.append(season)
				.append(year)
				.append(contractID)
				.append(contractLineItem)
				.append(dispatchPriority)
				.append(boxHandingInd)
				.append(updateReason)
				.append(knittedWoven)
				.append(customerOrder)
				.toHashCode();
	}
}