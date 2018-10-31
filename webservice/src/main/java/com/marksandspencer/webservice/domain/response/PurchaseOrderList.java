package com.marksandspencer.webservice.domain.response;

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
import com.marksandspencer.webservice.domain.enums.ReceivingSiteId;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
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
        "sendingLocation",
        "purchDept",
        "timestamp",
        "initialOrderRef",
        "initialOrderDate",
        "receivingSiteId",
        "receivingSite",
        "requestedDeliveryDate",
        "orderingPartyId",
        "lineItems"})

@JsonRootName(value = "listing")
public class PurchaseOrderList {


    @JsonProperty("orderNumber")
    @Id
    private String orderNumber;

    @JsonProperty("orderType")
    private OrderType orderType;

    @JsonProperty("msgType")
    private MsgType msgType;

    @JsonProperty("sendingLocationType")
    private SendingLocationType sendingLocationType;

    @JsonProperty("sendingLocation")
    private String sendingLocation;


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

    @JsonProperty("receivingSiteId")
    private ReceivingSiteId receivingSiteId;

    @JsonProperty("receivingSite")
    private String receivingSite;


    @JsonProperty("requestedDeliveryDate")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate requestedDeliveryDate;

    @JsonProperty("orderingPartyId")
    private String orderingPartyId;

    @JsonProperty("lineItems")
    private List<LineItem> lineItems = null;


    public PurchaseOrderList(String orderNumber, OrderType orderType, MsgType msgType, SendingLocationType sendingLocationType, String sendingLocation, String purchDept, Instant timestamp, String initialOrderRef,
                             LocalDate initialOrderDate, ReceivingSiteId receivingSiteId, String receivingSite, LocalDate requestedDeliveryDate, String orderingPartyId, List<LineItem> lineItems) {
        this.orderNumber = orderNumber;
        this.orderType = orderType;
        this.msgType = msgType;
        this.sendingLocationType = sendingLocationType;
        this.sendingLocation = sendingLocation;
        this.purchDept = purchDept;
        this.timestamp = timestamp;
        this.initialOrderRef = initialOrderRef;
        this.initialOrderDate = initialOrderDate;
        this.receivingSiteId = receivingSiteId;
        this.receivingSite = receivingSite;
        this.requestedDeliveryDate = requestedDeliveryDate;
        this.orderingPartyId = orderingPartyId;
        this.lineItems = lineItems;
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

    public SendingLocationType getSendingLocationType() {
        return sendingLocationType;
    }

    public void setSendingLocationType(SendingLocationType sendingLocationType) {
        this.sendingLocationType = sendingLocationType;
    }

    public String getSendingLocation() {
        return sendingLocation;
    }

    public void setSendingLocation(String sendingLocation) {
        this.sendingLocation = sendingLocation;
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

    public ReceivingSiteId getReceivingSiteId() {
        return receivingSiteId;
    }

    public void setReceivingSiteId(ReceivingSiteId receivingSiteId) {
        this.receivingSiteId = receivingSiteId;
    }

    public String getReceivingSite() {
        return receivingSite;
    }

    public void setReceivingSite(String receivingSite) {
        this.receivingSite = receivingSite;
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


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        PurchaseOrderList purchaseOrderDetails = (PurchaseOrderList) o;

        return new EqualsBuilder()
                .append(orderNumber, purchaseOrderDetails.orderNumber)
                .append(orderType, purchaseOrderDetails.orderType)
                .append(msgType, purchaseOrderDetails.msgType)
                .append(sendingLocationType, purchaseOrderDetails.sendingLocationType)
                .append(sendingLocation, purchaseOrderDetails.sendingLocation)
                .append(purchDept, purchaseOrderDetails.purchDept)
                .append(timestamp, purchaseOrderDetails.timestamp)
                .append(initialOrderRef, purchaseOrderDetails.initialOrderRef)
                .append(initialOrderDate, purchaseOrderDetails.initialOrderDate)
                .append(receivingSiteId, purchaseOrderDetails.receivingSiteId)
                .append(receivingSite, purchaseOrderDetails.receivingSite)
                .append(requestedDeliveryDate, purchaseOrderDetails.requestedDeliveryDate)
                .append(orderingPartyId, purchaseOrderDetails.orderingPartyId)
                .append(lineItems, purchaseOrderDetails.lineItems)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(19, 39)
                .append(orderNumber)
                .append(orderType)
                .append(msgType)
                .append(sendingLocationType)
                .append(sendingLocation)
                .append(purchDept)
                .append(timestamp)
                .append(initialOrderRef)
                .append(initialOrderDate)
                .append(receivingSiteId)
                .append(receivingSite)
                .append(requestedDeliveryDate)
                .append(orderingPartyId)
                .append(lineItems)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("orderNumber", orderNumber)
                .append("orderType", orderType)
                .append("msgType", msgType)
                .append("sendingLocationType", sendingLocationType)
                .append("sendingLocation", sendingLocation)
                .append("purchDept", purchDept)
                .append("timestamp", timestamp)
                .append("initialOrderRef", initialOrderRef)
                .append("initialOrderDate", initialOrderDate)
                .append("receivingSiteId", receivingSiteId)
                .append("receivingSite", receivingSite)
                .append("requestedDeliveryDate", requestedDeliveryDate)
                .append("orderingPartyId", orderingPartyId)
                .append("lineItems", lineItems)
                .toString();
    }


}
