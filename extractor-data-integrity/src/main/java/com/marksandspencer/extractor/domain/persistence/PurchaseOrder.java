package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.MsgType;
import com.marksandspencer.extractor.domain.enums.OrderType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.Instant;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "orderNumber",
        "orderType",
        "purchDept",
        "msgType",
        "messageId",
        "createdTimestamp"})
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class PurchaseOrder {

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    @Id
    public String orderNumber;

    @JsonProperty("orderType")
    @NotNull
    public OrderType orderType;


    @JsonProperty("purchDept")
    @NotNull
    public String purchDept;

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

    public String getPurchDept() {
        return purchDept;
    }

    public void setPurchDept(String purchDept) {
        this.purchDept = purchDept;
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
}
