
package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.enums.BoxHangingInd;
import com.marksandspencer.extractor.domain.enums.ChangeIndicator;
import com.marksandspencer.extractor.domain.enums.Season;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "lineItemId",
        "changeIndicator",
        "productId",
        "legacyProductId",
        "outerPackGtin",
        "totalQuantity",
        "orderUnit",
        "deliveryTime",
        "quantityPerOrderUnit",
        "boxHangingInd",
        "customerOrder",
        "season",
        "year"
        })
public class LineItemEventData {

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
    @JsonPropertyDescription("unique ID of the UPC. Mapped from E1EDP19/IDTNR where QUALF='003'")
    private String legacyProductId;

    @JsonProperty("outerPackGtin")
    @JsonPropertyDescription("unique ID of the Outerpack of the product where Article category is ZW,ZX,ZY,ZZ,ZU. Mapped from E1EDP19/IDTNR where QUALF='901'")
    private String outerPackGtin;

    @JsonProperty("totalQuantity")
    @JsonPropertyDescription("total quantity of the product ordered. Mapped from E1EDP01/MENGE. if null then set to 0")
    @NotNull
    private String totalQuantity;

    @JsonProperty("orderUnit")
    @JsonPropertyDescription("packID of the product ordered (or EA for each).  Mapping  E1EDP19/IDTNR where QUALF='001' concatenated with E1EDP01/MENEE (e.g. 000000021200085001DIS) where UOM not equal to KG, EA or POR - else just  map the base UoM ")
    @NotNull
    private String orderUnit;

    @JsonProperty("deliveryTime")
    @JsonPropertyDescription("Time of Delivery shift cycle E1EDP01/E1EDP20.EZEIT- Delivery shift cycle in 24hrs format HHMMSS")
    private String deliveryTime;

    @JsonProperty("quantityPerOrderUnit")
    @JsonPropertyDescription("quantity of the product in the order unit - i.e. number of eaches in a pack. Equivalent to conversation factor - map the value of (UoMToBaseUoMNominator divided by UoMToBaseUoMDenumerator")
    @NotNull
    private String quantityPerOrderUnit;

    @JsonProperty("customerOrder")
    @JsonPropertyDescription("used for any customer order specific information - e.g. text on a birthday cake")
    private CustomerOrderEventData customerOrder;

    @JsonProperty("season")
    @JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
    private Season season;

    @JsonProperty("year")
    @JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
    private String year;

    @JsonProperty("boxHangingInd")
    @JsonPropertyDescription("for C&H and indicates if product should be dispatched as boxed or hanging.")
    private BoxHangingInd boxHangingInd;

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

    public String getOuterPackGtin() {
        return outerPackGtin;
    }

    public void setOuterPackGtin(String outerPackGtin) {
        this.outerPackGtin = outerPackGtin;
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

    public String getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public String getQuantityPerOrderUnit() {
        return quantityPerOrderUnit;
    }

    public void setQuantityPerOrderUnit(String quantityPerOrderUnit) {
        this.quantityPerOrderUnit = quantityPerOrderUnit;
    }

    public CustomerOrderEventData getCustomerOrder() {
        return customerOrder;
    }

    public void setCustomerOrder(CustomerOrderEventData customerOrder) {
        this.customerOrder = customerOrder;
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

    public BoxHangingInd getBoxHangingInd() {
        return boxHangingInd;
    }

    public void setBoxHangingInd(BoxHangingInd boxHangingInd) {
        this.boxHangingInd = boxHangingInd;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LineItemEventData lineItem = (LineItemEventData) o;

        return new EqualsBuilder()
                .append(lineItemId, lineItem.lineItemId)
                .append(changeIndicator, lineItem.changeIndicator)
                .append(productId, lineItem.productId)
                .append(legacyProductId, lineItem.legacyProductId)
                .append(outerPackGtin, lineItem.outerPackGtin)
                .append(totalQuantity, lineItem.totalQuantity)
                .append(orderUnit, lineItem.orderUnit)
                .append(deliveryTime, lineItem.deliveryTime)
                .append(quantityPerOrderUnit, lineItem.quantityPerOrderUnit)
                .append(boxHangingInd, lineItem.boxHangingInd)
                .append(season, lineItem.season)
                .append(year, lineItem.year)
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
                .append(totalQuantity)
                .append(orderUnit)
                .append(deliveryTime)
                .append(quantityPerOrderUnit)
                .append(boxHangingInd)
                .append(season)
                .append(year)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("changeIndicator", changeIndicator)
                .append("productId", productId)
                .append("totalQuantity", totalQuantity)
                .append("orderUnit", orderUnit)
                .append("quantityPerOrderUnit", quantityPerOrderUnit)
                .append("boxHangingInd", boxHangingInd)
                .append("season", season)
                .append("year", year)
                .toString();
    }
}
