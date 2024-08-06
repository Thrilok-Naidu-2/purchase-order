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
import com.marksandspencer.webservice.domain.enums.ReceivingLocationType;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.factory.PurchaseOrderListDto;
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
        "sendingLocationId",
        "purchDept",
        "timestamp",
        "initialOrderRef",
        "initialOrderDate",
        "receivingLocationIdId",
        "receivingLocationId",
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

    public PurchaseOrderList(PurchaseOrderListDto purchaseOrderListDto) {
        this.orderNumber = purchaseOrderListDto.getOrderNumber();
        this.orderType = purchaseOrderListDto.getOrderType();
        this.msgType = purchaseOrderListDto.getMsgType();
        this.sendingLocationType = purchaseOrderListDto.getSendingLocationType();
        this.sendingLocationId = purchaseOrderListDto.getSendingLocationId();
        this.purchDept = purchaseOrderListDto.getPurchDept();
        this.timestamp = purchaseOrderListDto.getTimestamp();
        this.initialOrderRef = purchaseOrderListDto.getInitialOrderRef();
        this.initialOrderDate = purchaseOrderListDto.getInitialOrderDate();
        this.receivingLocationType = purchaseOrderListDto.getReceivingLocationType();
        this.receivingLocationId = purchaseOrderListDto.getReceivingLocationId();
        this.requestedDeliveryDate = purchaseOrderListDto.getRequestedDeliveryDate();
        this.orderingPartyId = purchaseOrderListDto.getOrderingPartyId();
        this.lineItems = purchaseOrderListDto.getLineItems();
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

    public ReceivingLocationType getreceivingLocationIdId() {
        return receivingLocationType;
    }

    public void setreceivingLocationIdId(ReceivingLocationType receivingLocationType) {
        this.receivingLocationType = receivingLocationType;
    }

    public String getreceivingLocationId() {
        return receivingLocationId;
    }

    public void setreceivingLocationId(String receivingLocationId) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        PurchaseOrderList purchaseOrderDetails = (PurchaseOrderList) o;

        return new EqualsBuilder()
                .append(orderNumber, purchaseOrderDetails.orderNumber)
                .append(orderType, purchaseOrderDetails.orderType)
                .append(msgType, purchaseOrderDetails.msgType)
                .append(sendingLocationType, purchaseOrderDetails.sendingLocationType)
                .append(sendingLocationId, purchaseOrderDetails.sendingLocationId)
                .append(purchDept, purchaseOrderDetails.purchDept)
                .append(timestamp, purchaseOrderDetails.timestamp)
                .append(initialOrderRef, purchaseOrderDetails.initialOrderRef)
                .append(initialOrderDate, purchaseOrderDetails.initialOrderDate)
                .append(receivingLocationType, purchaseOrderDetails.receivingLocationType)
                .append(receivingLocationId, purchaseOrderDetails.receivingLocationId)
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
                .append(sendingLocationId)
                .append(purchDept)
                .append(timestamp)
                .append(initialOrderRef)
                .append(initialOrderDate)
                .append(receivingLocationType)
                .append(receivingLocationId)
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
                .append("sendingLocationId", sendingLocationId)
                .append("purchDept", purchDept)
                .append("timestamp", timestamp)
                .append("initialOrderRef", initialOrderRef)
                .append("initialOrderDate", initialOrderDate)
                .append("receivingLocationType", receivingLocationType)
                .append("receivingLocationId", receivingLocationId)
                .append("requestedDeliveryDate", requestedDeliveryDate)
                .append("orderingPartyId", orderingPartyId)
                .append("lineItems", lineItems)
                .toString();
    }


}
