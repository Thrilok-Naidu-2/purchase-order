package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.enums.BusinessUnit;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.ShippingMethod;
import com.marksandspencer.extractor.domain.persistence.kafka.LineItem;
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
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "orderNumber",
        "orderType",
        "msgType",
        "messageId",
        "correlationId",
        "createdTimestamp",
        "sendingLocationType",
        "sendingLocationId",
        "sendSapCode",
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
        "rtmPartyId",
        "reprocessorPartyId",
        "shippingMethod",
        "lineItems"})
@Document(collection = "#{@applicationConfig.getCollectionName()}")
// This indexing improves the performance of the listing endpoint.
@CompoundIndexes({
        @CompoundIndex(def = "{'lineItems.productId':1, 'orderType':1}", name = "lineItems_productId_orderType", background = true)
})
public class PurchaseOrder {

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    @Id
    public String orderNumber;

    @JsonProperty("orderType")
    @NotNull
    // This indexing improves the performance of the listing endpoint.
    @Indexed(name = "orderType_1", background = true)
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

    @JsonProperty("correlationId")
    private String correlationId;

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

    @JsonProperty("sendSapCode")
    @Size(max = 10)
    public String sendSapCode;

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

    @JsonProperty("recSapCode")
    @Size(max = 4)
    public String recSapCode;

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

    @JsonProperty("forwardingAgentId")
    public String forwardingAgentId;

    @JsonProperty("invoicingPartyId")
    public String invoicingPartyId;

    @JsonProperty("orderingPartyId")
    public String orderingPartyId;

    @JsonProperty("rtmPartyId")
    public String rtmPartyId;

    @JsonProperty("reprocessorPartyId")
    public String reprocessorPartyId;

    @JsonProperty("shippingMethod")
    public ShippingMethod shippingMethod;

    @JsonProperty("lineItems")
    @Valid
    @NotNull
    public List<LineItem> lineItems = null;

    @JsonProperty("offset")
    private String offset;

    @JsonIgnore
    @LastModifiedDate
    private Instant lastUpdated;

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

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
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

    public String getSendSapCode() {
        return sendSapCode;
    }

    public void setSendSapCode(String sendSapCode) {
        this.sendSapCode = sendSapCode;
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

    public String getForwardingAgentId() {
        return forwardingAgentId;
    }

    public void setForwardingAgentId(String forwardingAgentId) {
        this.forwardingAgentId = forwardingAgentId;
    }

    public String getInvoicingPartyId() {
        return invoicingPartyId;
    }

    public void setInvoicingPartyId(String invoicingPartyId) {
        this.invoicingPartyId = invoicingPartyId;
    }

    public String getOrderingPartyId() {
        return orderingPartyId;
    }

    public void setOrderingPartyId(String orderingPartyId) {
        this.orderingPartyId = orderingPartyId;
    }

    public String getRtmPartyId() {
        return rtmPartyId;
    }

    public void setRtmPartyId(String rtmPartyId) {
        this.rtmPartyId = rtmPartyId;
    }

    public String getReprocessorPartyId() {
        return reprocessorPartyId;
    }

    public void setReprocessorPartyId(String reprocessorPartyId) {
        this.reprocessorPartyId = reprocessorPartyId;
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

    public void setLineItems(List<LineItem> lineItems) {
        this.lineItems = lineItems;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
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

        PurchaseOrder that = (PurchaseOrder) o;

        return new EqualsBuilder()
                .append(orderNumber, that.orderNumber)
                .append(orderType, that.orderType)
                .append(purchaseOrderType, that.purchaseOrderType)
                .append(businessUnit, that.businessUnit)
                .append(msgType, that.msgType)
                .append(messageId, that.messageId)
                .append(correlationId, that.correlationId)
                .append(createdTimestamp, that.createdTimestamp)
                .append(sendingLocationType, that.sendingLocationType)
                .append(sendingLocationId, that.sendingLocationId)
                .append(sendSapCode, that.sendSapCode)
                .append(supplierFactoryId, that.supplierFactoryId)
                .append(purchDept, that.purchDept)
                .append(timestamp, that.timestamp)
                .append(initialOrderRef, that.initialOrderRef)
                .append(initialOrderDate, that.initialOrderDate)
                .append(receivingLocationType, that.receivingLocationType)
                .append(receivingLocationId, that.receivingLocationId)
                .append(recSapCode, that.recSapCode)
                .append(requestedDeliveryDate, that.requestedDeliveryDate)
                .append(fobDate, that.fobDate)
                .append(forwardingAgentId, that.forwardingAgentId)
                .append(invoicingPartyId, that.invoicingPartyId)
                .append(orderingPartyId, that.orderingPartyId)
                .append(rtmPartyId, that.rtmPartyId)
                .append(reprocessorPartyId, that.reprocessorPartyId)
                .append(shippingMethod, that.shippingMethod)
                .append(lineItems, that.lineItems)
                .append(offset, that.offset)
                .append(lastUpdated, that.lastUpdated)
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
                .append(correlationId)
                .append(createdTimestamp)
                .append(sendingLocationType)
                .append(sendingLocationId)
                .append(sendSapCode)
                .append(supplierFactoryId)
                .append(purchDept)
                .append(timestamp)
                .append(initialOrderRef)
                .append(initialOrderDate)
                .append(receivingLocationType)
                .append(receivingLocationId)
                .append(recSapCode)
                .append(requestedDeliveryDate)
                .append(fobDate)
                .append(forwardingAgentId)
                .append(invoicingPartyId)
                .append(orderingPartyId)
                .append(rtmPartyId)
                .append(reprocessorPartyId)
                .append(shippingMethod)
                .append(lineItems)
                .append(offset)
                .append(lastUpdated)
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
                .append("correlationId", correlationId)
                .append("createdTimestamp", createdTimestamp)
                .append("sendingLocationType", sendingLocationType)
                .append("sendingLocationId", sendingLocationId)
                .append("sendSapCode", sendSapCode)
                .append("supplierFactoryId", supplierFactoryId)
                .append("purchDept", purchDept)
                .append("timestamp", timestamp)
                .append("initialOrderRef", initialOrderRef)
                .append("initialOrderDate", initialOrderDate)
                .append("receivingLocationType", receivingLocationType)
                .append("receivingLocationId", receivingLocationId)
                .append("recSapCode", recSapCode)
                .append("requestedDeliveryDate", requestedDeliveryDate)
                .append("fobDate", fobDate)
                .append("forwardingAgentId", forwardingAgentId)
                .append("invoicingPartyId", invoicingPartyId)
                .append("orderingPartyId", orderingPartyId)
                .append("rtmPartyId", rtmPartyId)
                .append("reprocessorPartyId", reprocessorPartyId)
                .append("shippingMethod", shippingMethod)
                .append("lineItems", lineItems)
                .append("offset", offset)
                .append("lastUpdated", lastUpdated)
                .toString();
    }
}