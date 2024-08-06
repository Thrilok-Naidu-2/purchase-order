package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.BusinessUnit;
import com.marksandspencer.extractor.domain.enums.MsgType;
import com.marksandspencer.extractor.domain.enums.OrderType;
import com.marksandspencer.extractor.domain.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.enums.ShippingMethod;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "orderNumber",
        "orderType",
        "purchaseOrderType",
        "businessUnit",
        "msgType",
        "messageId",
        "createdTimestamp",
        "sendingLocationType",
        "sendingLocationId",
        "supplierFactoryId",
        "purchDept",
        "timestamp",
        "initialOrderRef",
        "initialOrderDate",
        "receivingLocationType",
        "recSapCode",
        "requestedDeliveryDate",
        "fobDate",
        "shippingMethod",
        "lineItems"})
public class PurchaseOrderEventData {

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    public String orderNumber;

    @JsonProperty("orderType")
    @NotNull
    public OrderType orderType;

    @JsonProperty("purchaseOrderType")
    public String purchaseOrderType;

    @JsonProperty("businessUnit")
    public BusinessUnit businessUnit;

    @JsonProperty("msgType")
    @NotNull
    public MsgType msgType;

    @JsonProperty("messageId")
    @NotNull
    private String messageId;

    @JsonProperty("createdTimestamp")
    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimestamp;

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
    public String initialOrderRef = "0";

    @JsonProperty("initialOrderDate")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate initialOrderDate;

    @JsonProperty("receivingLocationType")
    @NotNull
    public ReceivingLocationType receivingLocationType;

    @JsonProperty("recSapCode")
    @Size(max = 4)
    public String recSapCode;

    @JsonProperty("requestedDeliveryDate")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate requestedDeliveryDate;

    @JsonProperty("fobDate")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate fobDate;

    @JsonProperty("shippingMethod")
    public ShippingMethod shippingMethod;

    @JsonProperty("lineItems")
    @Valid
    @NotNull
    public List<LineItemEventData> lineItems = null;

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

    public MsgType getMsgType() {
        return msgType;
    }

    public void setMsgType(MsgType msgType) {
        this.msgType = msgType;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(Instant createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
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

    public String getRecSapCode() {
        return recSapCode;
    }

    public void setRecSapCode(String recSapCode) {
        this.recSapCode = recSapCode;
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

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public List<LineItemEventData> getLineItems() {
        return lineItems;
    }

    public void setLineItems(List<LineItemEventData> lineItems) {
        this.lineItems = lineItems;
    }

    public BusinessUnit getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnit businessUnit) {
        this.businessUnit = businessUnit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        PurchaseOrderEventData that = (PurchaseOrderEventData) o;

        return new EqualsBuilder()
                .append(orderNumber, that.orderNumber)
                .append(orderType, that.orderType)
                .append(purchaseOrderType, that.purchaseOrderType)
                .append(businessUnit, that.businessUnit)
                .append(msgType, that.msgType)
                .append(messageId, that.messageId)
                .append(createdTimestamp, that.createdTimestamp)
                .append(sendingLocationType, that.sendingLocationType)
                .append(sendingLocationId, that.sendingLocationId)
                .append(supplierFactoryId, that.supplierFactoryId)
                .append(purchDept, that.purchDept)
                .append(timestamp, that.timestamp)
                .append(initialOrderRef, that.initialOrderRef)
                .append(initialOrderDate, that.initialOrderDate)
                .append(receivingLocationType, that.receivingLocationType)
                .append(recSapCode, that.recSapCode)
                .append(requestedDeliveryDate, that.requestedDeliveryDate)
                .append(fobDate, that.fobDate)
                .append(shippingMethod, that.shippingMethod)
                .append(lineItems, that.lineItems)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(orderNumber)
                .append(orderType)
                .append(purchaseOrderType)
                .append(businessUnit)
                .append(msgType)
                .append(messageId)
                .append(createdTimestamp)
                .append(sendingLocationType)
                .append(sendingLocationId)
                .append(supplierFactoryId)
                .append(purchDept)
                .append(timestamp)
                .append(initialOrderRef)
                .append(initialOrderDate)
                .append(receivingLocationType)
                .append(recSapCode)
                .append(requestedDeliveryDate)
                .append(fobDate)
                .append(shippingMethod)
                .append(lineItems)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("orderNumber", orderNumber)
                .append("orderType", orderType)
                .append("purchaseOrderType", purchaseOrderType)
                .append("businessUnit", businessUnit)
                .append("msgType", msgType)
                .append("messageId", messageId)
                .append("createdTimestamp", createdTimestamp)
                .append("sendingLocationType", sendingLocationType)
                .append("sendingLocationId", sendingLocationId)
                .append("supplierFactoryId", supplierFactoryId)
                .append("purchDept", purchDept)
                .append("timestamp", timestamp)
                .append("initialOrderRef", initialOrderRef)
                .append("initialOrderDate", initialOrderDate)
                .append("receivingLocationType", receivingLocationType)
                .append("recSapCode", recSapCode)
                .append("requestedDeliveryDate", requestedDeliveryDate)
                .append("fobDate", fobDate)
                .append("shippingMethod", shippingMethod)
                .append("lineItems", lineItems)
                .toString();
    }
}