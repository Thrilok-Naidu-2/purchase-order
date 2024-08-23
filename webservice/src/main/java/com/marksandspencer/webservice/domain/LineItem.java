
package com.marksandspencer.webservice.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.webservice.domain.enums.BoxHangingInd;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.Season;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "lineItemId",
        "changeIndicator",
        "productId",
        "legacyProductId",
        "outerPackGtin",
        "recStorageLocation",
        "ultimateReceivingLocationId",
        "ultRecSapCode",
        "lineItemRefNumber",
        "totalQuantity",
        "orderUnit",
        "quantityPerOrderUnit",
        "netweight",
        "unitsOfWeight",
        "deliveryTime",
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
    @Schema(description = "unique reference of the line item. Mapped from E1EDP01/POSEX")
    @JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/POSEX")
    @NotNull
    private String lineItemId;

    @JsonProperty("changeIndicator")
    @Schema(description = "unique reference of the line item. Mapped from E1EDP01/ACTION. If 001 the map to Create, if 002 map to Change, if 003 map to Delete")
    @JsonPropertyDescription("unique reference of the line item. Mapped from E1EDP01/ACTION. If 001 the map to Create, if 002 map to Change, if 003 map to Delete")
    @NotNull
    private ChangeIndicator changeIndicator;

    @JsonProperty("productId")
    @Schema(description = "unique ID of the product. Mapped from E1EDP19/IDTNR where QUALF='001")
    @JsonPropertyDescription("unique ID of the product. Mapped from E1EDP19/IDTNR where QUALF='001'")
    @NotNull
    @Indexed(name = "productId_1", background = true)
    private String productId;

    @JsonProperty("legacyProductId")
    @Schema(description = "unique ID of the UPC. Mapped from E1EDP19/IDTNR where QUALF='003' ")
    @JsonPropertyDescription("unique ID of the UPC. Mapped from E1EDP19/IDTNR where QUALF='003' ")
    private String legacyProductId;

    @JsonProperty("outerPackGtin")
    @Schema(description = "unique ID of the Outerpack of the product where Article category is  ZW,ZX,ZY,ZZ. Mapped from E1EDP19/IDTNR where QUALF='901'")
    @JsonPropertyDescription("unique ID of the Outerpack of the product where Article category is  ZW,ZX,ZY,ZZ. Mapped from E1EDP19/IDTNR where QUALF='901'")
    private String outerPackGtin;

    @JsonProperty("recStorageLocation")
    @Schema(description = "Receiving storage location. Mapped from E1EDP01/LGORT")
    @JsonPropertyDescription("Receiving storage location. Mapped from E1EDP01/LGORT")
    private String recStorageLocation;

    @JsonProperty("ultimateReceivingLocationId")
    @Schema(description = "GLN of final destination mapped from E1EDP01/WERKS and converted to GLN. ")
    @JsonPropertyDescription("GLN of final destination mapped from E1EDP01/WERKS and converted to GLN. ")
    @Size(min = 13, max = 13)
    @NotNull
    private String ultimateReceivingLocationId;

    @JsonProperty("ultRecSapCode")
    @Schema(description = "legacy site ID from SAP for applications mapped from E1EDP01/WERKS")
    @JsonPropertyDescription("legacy site ID from SAP for applications mapped from E1EDP01/WERKS")
    @Size(max = 4)
    private String ultRecSapCode;

    @JsonProperty("lineItemRefNumber")
    @Schema(description = "this is an reference to the line item in the initial order request. ")
    @JsonPropertyDescription("this is an reference to the line item in the initial order request. ")
    private String lineItemRefNumber;

    @JsonProperty("totalQuantity")
    @Schema(description = "total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
    @JsonPropertyDescription("total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
    @NotNull
    private String totalQuantity;

    @JsonProperty("orderUnit")
    @Schema(description = "packID of the product ordered (or EA for each).  Mapping  E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just  map the base UoM ")
    @JsonPropertyDescription("packID of the product ordered (or EA for each).  Mapping  E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just  map the base UoM ")
    @NotNull
    private String orderUnit;

    @JsonProperty("quantityPerOrderUnit")
    @Schema(description = "quantity of the product in the order unit - i.e. number of eaches in a pack. Equivalent to conversation factor - map the value of (UoMToBaseUoMNominator divided by UoMToBaseUoMDenumerator")
    @JsonPropertyDescription("quantity of the product in the order unit - i.e. number of eaches in a pack. Equivalent to conversation factor - map the value of (UoMToBaseUoMNominator divided by UoMToBaseUoMDenumerator")
    @NotNull
    private String quantityPerOrderUnit;

    @JsonProperty("netweight")
    @Schema(description = "net weight of product. E1EDP01/NTGEW")
    @JsonPropertyDescription("net weight of product. E1EDP01/NTGEW")
    private String netweight;

    @JsonProperty("unitsOfWeight")
    @Schema(description = "net weight of product. E1EDP01/GEWEI")
    @JsonPropertyDescription("net weight of product. E1EDP01/GEWEI")
    private String unitsOfWeight;

    @JsonProperty("season")
    @Schema(description = "The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
    @JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
    private Season season;

    @JsonProperty("year")
    @Schema(description = "The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
    @JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
    private String year;

    @JsonProperty("contractID")
    @Schema(description = "contract number for which conditions are derived from. Map from E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='005'")
    @JsonPropertyDescription("contract number for which conditions are derived from. Map from E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='005'")
    private String contractID;

    @JsonProperty("contractLineItem")
    @Schema(description = "line item within contract. doesn't this use Map from E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='005'")
    @JsonPropertyDescription("line item within contract. doesn't this use Map from E1EDP01/E1EDP02/ZIELE where E1EDP01/E1EDP02/QUALF='005'")
    private String contractLineItem;

    @JsonProperty("dispatchPriority")
    @Schema(description = "Priority of dispatch. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZDESP_PRTY")
    @JsonPropertyDescription("Priority of dispatch. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZDESP_PRTY")
    private String dispatchPriority;

    @JsonProperty("boxHangingInd")
    @Schema(description = "for C&H and indicates if product should be dispatched as boxed or hanging.")
    @JsonPropertyDescription("for C&H and indicates if product should be dispatched as boxed or hanging.")
    private BoxHangingInd boxHangingInd;

    @JsonProperty("updateReason")
    @Schema(description = "reason for order change, this includes the status. Map  from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_REASON")
    @JsonPropertyDescription("reason for order change, this includes the status. Map  from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_REASON")
    private String updateReason;

    @JsonProperty("deliveryTime")
    @Schema(description = "Time of Delivery shift cycle  E1EDP01/E1EDP20.EZEIT-Delivery shift cycle")
    @JsonPropertyDescription("Time of Delivery shift cycle  E1EDP01/E1EDP20.EZEIT-Delivery shift cycle")
    @Size(max = 8)
    private String deliveryTime;


    @JsonProperty("customerOrder")
    @Schema(description = "used for any customer order specific information - e.g. text on a birthday cake")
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

    public BoxHangingInd getBoxHangingInd() {
        return boxHangingInd;
    }

    public void setBoxHangingInd(BoxHangingInd boxHangingInd) {
        this.boxHangingInd = boxHangingInd;
    }

    public String getUpdateReason() {
        return updateReason;
    }

    public void setUpdateReason(String updateReason) {
        this.updateReason = updateReason;
    }

    public CustomerOrder getCustomerOrder() {
        return customerOrder;
    }

    public void setCustomerOrder(CustomerOrder customerOrder) {
        this.customerOrder = customerOrder;
    }

    public String getOuterPackGtin() {
        return outerPackGtin;
    }

    public void setOuterPackGtin(String outerPackGtin) {
        this.outerPackGtin = outerPackGtin;
    }

    public String getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LineItem lineItem = (LineItem) o;

        return new EqualsBuilder()
                .append(lineItemId, lineItem.lineItemId)
                .append(changeIndicator, lineItem.changeIndicator)
                .append(productId, lineItem.productId)
                .append(legacyProductId, lineItem.legacyProductId)
                .append(outerPackGtin, lineItem.outerPackGtin)
                .append(recStorageLocation, lineItem.recStorageLocation)
                .append(ultimateReceivingLocationId, lineItem.ultimateReceivingLocationId)
                .append(ultRecSapCode, lineItem.ultRecSapCode)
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
                .append(boxHangingInd, lineItem.boxHangingInd)
                .append(updateReason, lineItem.updateReason)
                .append(deliveryTime, lineItem.deliveryTime)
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
                .append(outerPackGtin)
                .append(recStorageLocation)
                .append(ultimateReceivingLocationId)
                .append(ultRecSapCode)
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
                .append(boxHangingInd)
                .append(updateReason)
                .append(deliveryTime)
                .append(customerOrder)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("lineItemId", lineItemId)
                .append("changeIndicator", changeIndicator)
                .append("productId", productId)
                .append("legacyProductId", legacyProductId)
                .append("outerPackGtin", outerPackGtin)
                .append("recStorageLocation", recStorageLocation)
                .append("ultimateReceivingLocationId", ultimateReceivingLocationId)
                .append("ultRecSapCode", ultRecSapCode)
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
                .append("boxHangingInd", boxHangingInd)
                .append("updateReason", updateReason)
                .append(deliveryTime, deliveryTime)
                .append("customerOrder", customerOrder)
                .toString();
    }
}
