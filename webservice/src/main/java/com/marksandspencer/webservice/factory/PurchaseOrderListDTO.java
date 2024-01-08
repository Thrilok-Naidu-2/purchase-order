package com.marksandspencer.webservice.factory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingLocationType;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
            "orderNumber",
            "orderType",
            "msgType",
            "sendingLocationType",
            "sendingLocationId",
            "purchDept",
            "timestamp",
            "initialOrderRef",
            "initialOrderDate",
            "receivingLocationId",
            "requestedDeliveryDate",
            "orderingPartyId",
            "lineItems"})

public class PurchaseOrderListDTO {
        @JsonProperty("orderNumber")
        @Id
        private String orderNumber;

        @JsonProperty("orderType")
        private OrderType orderType;

        @JsonProperty("msgType")
        private MsgType msgType;

        @JsonProperty("sendingLocationType")
        private SendingLocationType sendingLocationType;

        @JsonProperty("sendingLocationId")
        private String sendingLocationId;


        @JsonProperty("purchDept")
        private String purchDept;

        @JsonProperty("timestamp")
        @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
        @JsonSerialize(using = CustomInstantIsoSerializer.class)
        private Instant timestamp;

        @JsonProperty("initialOrderRef")
        private String initialOrderRef;

        @JsonProperty("initialOrderDate")
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate initialOrderDate;

        @JsonProperty("receivingLocationType")
        private ReceivingLocationType receivingLocationType;

        @JsonProperty("receivingLocationId")
        private String receivingLocationId;


        @JsonProperty("requestedDeliveryDate")
        @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
        @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
        private LocalDate requestedDeliveryDate;

        @JsonProperty("orderingPartyId")
        private String orderingPartyId;

        @JsonProperty("lineItems")
        private List<LineItem> lineItems = null;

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

    public String getOrderingPartyId() {
        return orderingPartyId;
    }

    public void setOrderingPartyId(String orderingPartyId) {
        this.orderingPartyId = orderingPartyId;
    }

    public List<LineItem> getLineItems() {
        return lineItems;
    }

    public void setLineItems(List<LineItem> lineItems) {
        this.lineItems = lineItems;
    }
}
