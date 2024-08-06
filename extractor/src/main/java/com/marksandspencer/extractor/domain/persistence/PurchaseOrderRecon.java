package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.enums.BusinessUnit;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "messageId",
        "orderNumber",
        "orderType",
        "businessUnit",
        "msgType",
        "createdTimestamp",
        "purchDept"})
@Document(collection = "#{@applicationConfig.getReconCollectionName()}")
public class PurchaseOrderRecon {

    @JsonProperty("messageId")
    @NotNull
    @Id
    private String messageId;

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    public String orderNumber;

    @JsonProperty("orderType")
    @NotNull
    public OrderType orderType;

    @JsonProperty("businessUnit")
    public BusinessUnit businessUnit;

    @JsonProperty("msgType")
    @NotNull
    public MsgType msgType;

    @JsonProperty("createdTimestamp")
    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimestamp;

    @JsonProperty("purchDept")
    @NotNull
    public String purchDept;

    @JsonProperty("offset")
    private String offset;

    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @LastModifiedDate
    private Instant lastUpdated;

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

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

    public MsgType getMsgType() {
        return msgType;
    }

    public void setMsgType(MsgType msgType) {
        this.msgType = msgType;
    }

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(Instant createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public String getPurchDept() {
        return purchDept;
    }

    public void setPurchDept(String purchDept) {
        this.purchDept = purchDept;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public BusinessUnit getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnit businessUnit) {
        this.businessUnit = businessUnit;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(7, 17)
                .append(orderNumber)
                .append(orderType)
                .append(businessUnit)
                .append(msgType)
                .append(messageId)
                .append(createdTimestamp)
                .append(purchDept)
                .append(offset)
                .toHashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        PurchaseOrderRecon that = (PurchaseOrderRecon) o;

        return new EqualsBuilder()
                .append(orderNumber, that.orderNumber)
                .append(orderType, that.orderType)
                .append(businessUnit, that.businessUnit)
                .append(msgType, that.msgType)
                .append(messageId, that.messageId)
                .append(createdTimestamp, that.createdTimestamp)
                .append(purchDept, that.purchDept)
                .append(offset, that.offset)
                .isEquals();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("orderNumber", orderNumber)
                .append("orderType", orderType)
                .append("businessUnit", businessUnit)
                .append("msgType", msgType)
                .append("messageId", messageId)
                .append("createdTimestamp", createdTimestamp)
                .append("purchDept", purchDept)
                .append("offset", offset)
                .toString();
    }
}
