package com.marksandspencer.webservice.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.enums.BusinessUnit;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingLocationType;
import com.marksandspencer.webservice.domain.enums.Season;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.domain.enums.ShippingMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "orderNumber",
        "orderType",
        "purchaseOrderType",
        "businessUnit",
        "sendingLocationType",
        "sendingLocationId",
        "supplierFactoryId",
        "purchDept",
        "timestamp",
        "initialOrderRef",
        "initialOrderDate",
        "receivingLocationType",
        "receivingLocationId",
        "recSapCode",
        "requestedDeliveryDate",
        "fobDate",
        "forwardingAgentId",
        "invoicingPartyId",
        "orderingPartyId",
        "shippingMethod",
        "season",
        "year"})
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class PurchaseOrderWrapper {

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    @Id
    public String orderNumber;

    @JsonProperty("orderType")
    @NotNull
    public OrderType orderType;

    @JsonProperty("purchaseOrderType")
    public String purchaseOrderType;

    @JsonProperty("businessUnit")
    public BusinessUnit businessUnit;

    @JsonProperty("sendingLocationType")
    @NotNull
    public SendingLocationType sendingLocationType;

    @JsonProperty("sendingLocationId")
    @Size(min = 13, max = 13)
    @NotNull
    public String sendingLocationId;

    @JsonProperty("supplierFactoryId")
    @Size(min = 13, max = 13)
    public String supplierFactoryId;

    @JsonProperty("purchDept")
    @NotNull
    public String purchDept;

    @JsonProperty("timestamp")
    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant timestamp;

    @JsonProperty("initialOrderRef")
    @NotNull
    @Indexed(name = "initialOrderRef_1", background = true)
    public String initialOrderRef = "0";

    @JsonProperty("initialOrderDate")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate initialOrderDate;

    @JsonProperty("receivingLocationType")
    @NotNull
    public ReceivingLocationType receivingLocationType;

    @JsonProperty("receivingLocationId")
    @Size(min = 13, max = 13)
    @NotNull
    public String receivingLocationId;

    @JsonProperty("requestedDeliveryDate")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Indexed(name = "requestedDelivery_1", background = true)
    private LocalDate requestedDeliveryDate;

    @JsonProperty("fobDate")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate fobDate;

    @JsonProperty("orderingPartyId")
    public String orderingPartyId;

    @JsonProperty("shippingMethod")
    public ShippingMethod shippingMethod;

    @JsonIgnore
    @Valid
    @NotNull
    public List<LineItem> lineItems = null;

    @JsonProperty("season")
    @JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
    private Season season;

    @JsonProperty("year")
    @JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
    private String year;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public String getPurchaseOrderType() {
        return purchaseOrderType;
    }

    public void setPurchaseOrderType(String purchaseOrderType) {
        this.purchaseOrderType = purchaseOrderType;
    }

    public BusinessUnit getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnit businessUnit) {
        this.businessUnit = businessUnit;
    }

    public SendingLocationType getSendingLocationType() {
        return sendingLocationType;
    }

    public void setSendingLocationType(SendingLocationType sendingLocationType) {
        this.sendingLocationType = sendingLocationType;
    }

    public String getSendingLocationId() {
        return sendingLocationId;
    }

    public void setSendingLocationId(String sendingLocationId) {
        this.sendingLocationId = sendingLocationId;
    }


    public String getSupplierFactoryId() {
        return supplierFactoryId;
    }

    public void setSupplierFactoryId(String supplierFactoryId) {
        this.supplierFactoryId = supplierFactoryId;
    }

    public String getPurchDept() {
        return purchDept;
    }

    public void setPurchDept(String purchDept) {
        this.purchDept = purchDept;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getInitialOrderRef() {
        return initialOrderRef;
    }

    public void setInitialOrderRef(String initialOrderRef) {
        this.initialOrderRef = initialOrderRef;
    }

    public LocalDate getInitialOrderDate() {
        return initialOrderDate;
    }

    public void setInitialOrderDate(LocalDate initialOrderDate) {
        this.initialOrderDate = initialOrderDate;
    }

    public ReceivingLocationType getReceivingLocationType() {
        return receivingLocationType;
    }

    public void setReceivingLocationType(ReceivingLocationType receivingLocationType) {
        this.receivingLocationType = receivingLocationType;
    }

    public String getReceivingLocationId() {
        return receivingLocationId;
    }

    public void setReceivingLocationId(String receivingLocationId) {
        this.receivingLocationId = receivingLocationId;
    }


    public LocalDate getRequestedDeliveryDate() {
        return requestedDeliveryDate;
    }

    public void setRequestedDeliveryDate(LocalDate requestedDeliveryDate) {
        this.requestedDeliveryDate = requestedDeliveryDate;
    }

    public LocalDate getFobDate() {
        return fobDate;
    }

    public void setFobDate(LocalDate fobDate) {
        this.fobDate = fobDate;
    }

    public String getOrderingPartyId() {
        return orderingPartyId;
    }

    public void setOrderingPartyId(String orderingPartyId) {
        this.orderingPartyId = orderingPartyId;
    }


    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public List<LineItem> getLineItems() {
        return lineItems;
    }

    public void setLineItems(final List<LineItem> lineItems) {
        this.lineItems = lineItems;
    }

    public Season getSeason() {
        Season matchedSeason = null;
        if (!lineItems.isEmpty()) {
            matchedSeason = lineItems.get(0).getSeason();
        }
        return matchedSeason;
    }

    public void setSeason(final Season season) {
        this.season = season;
    }

    public String getYear() {

        String matchedYear = null;
        if (!lineItems.isEmpty()) {
            matchedYear = lineItems.get(0).getYear();
        }
        return matchedYear;
    }

    public void setYear(String year) {
        this.year = year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        PurchaseOrderWrapper that = (PurchaseOrderWrapper) o;

        return new EqualsBuilder()
                .append(orderNumber, that.orderNumber)
                .append(orderType, that.orderType)
                .append(sendingLocationType, that.sendingLocationType)
                .append(sendingLocationId, that.sendingLocationId)
                .append(supplierFactoryId, that.supplierFactoryId)
                .append(purchDept, that.purchDept)
                .append(timestamp, that.timestamp)
                .append(initialOrderRef, that.initialOrderRef)
                .append(initialOrderDate, that.initialOrderDate)
                .append(receivingLocationType, that.receivingLocationType)
                .append(receivingLocationId, that.receivingLocationId)
                .append(requestedDeliveryDate, that.requestedDeliveryDate)
                .append(fobDate, that.fobDate)
                .append(orderingPartyId, that.orderingPartyId)
                .append(shippingMethod, that.shippingMethod)
                .append(season, that.season)
                .append(year, that.year)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(orderNumber)
                .append(orderType)
                .append(sendingLocationType)
                .append(sendingLocationId)
                .append(supplierFactoryId)
                .append(purchDept)
                .append(timestamp)
                .append(initialOrderRef)
                .append(initialOrderDate)
                .append(receivingLocationType)
                .append(receivingLocationId)
                .append(requestedDeliveryDate)
                .append(fobDate)
                .append(orderingPartyId)
                .append(shippingMethod)
                .append(season)
                .append(year)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("orderNumber", orderNumber)
                .append("orderType", orderType)
                .append("sendingLocationType", sendingLocationType)
                .append("sendingLocationId", sendingLocationId)
                .append("supplierFactoryId", supplierFactoryId)
                .append("purchDept", purchDept)
                .append("timestamp", timestamp)
                .append("initialOrderRef", initialOrderRef)
                .append("initialOrderDate", initialOrderDate)
                .append("receivingLocationType", receivingLocationType)
                .append("receivingLocationId", receivingLocationId)
                .append("requestedDeliveryDate", requestedDeliveryDate)
                .append("fobDate", fobDate)
                .append("orderingPartyId", orderingPartyId)
                .append("shippingMethod", shippingMethod)
                .append("season", season)
                .append("year", year)
                .toString();
    }
}