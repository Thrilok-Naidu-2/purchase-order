package com.marksandspencer.webservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import com.marksandspencer.webservice.domain.enums.BusinessUnit;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingLocationType;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.domain.enums.ShippingMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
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
public class PurchaseOrder {

    @JsonProperty("orderNumber")
    @Schema(description = "This is the PO number mapped from E1EDK01/BELNR")
    @Size(max = 35)
    @NotNull
    @Id
    public String orderNumber;

    @JsonProperty("orderType")
    @Schema(description = "This is the type of order mapped from E1EDK01/BSART, where if the first 2 chars are 'ZP' then PurchaseOrder and if the first 2 chars are 'ZS' then STO")
    @NotNull
    public OrderType orderType;

    @JsonProperty("purchaseOrderType")
    @Schema(description = "Purchase order type field mapped from E1EDK01.BSART")
    public String purchaseOrderType;

    @JsonProperty("businessUnit")
    @Schema(description = "This defines which business unit the order is for Foods or CnH. The purchasing Department in Look in field PAGRU where E1EDKA1/PARVW = 'AG' indicates if the PO is Foods (Fxx) or C&H (Txx)")
    public BusinessUnit businessUnit;

    @JsonProperty("msgType")
    @Schema(description = "This is the type of PO mapped from EDI_DC40/MESTYP ORDERS = create, ORDCHG = change. Cancelled is setting quantity to zero via a change. If all items are set to zero then SAP PO sets the msgType to Cancelled")
    @NotNull
    public MsgType msgType;

    @JsonProperty("messageId")
    @Schema(description = "Unique message id of the source I2726 message.")
    @NotNull
    private String messageId;

    @JsonProperty("correlationId")
    @Schema(description = "Sending application defined and used for correlating bi-directional transactions or related messages (it could be an alternative message ID - e.g. PO request number). The correlation id is unique by source system and is not guaranteed to be unique across multiple systems")
    private String correlationId;

    @JsonProperty("createdTimestamp")
    @Schema(description = "Created timestamp of the source I2726 message.")
    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimestamp;

    @JsonProperty("sendingLocationType")
    @Schema(description = "Determine if the Location refers to a site or supplier. This is because we have not decided if a GLN would be used instead of a supplier. Based on the SAP definition that POs are only sent to suppliers and STO are sent to locations use orderType")
    @NotNull
    public SendingLocationType sendingLocationType;

    @JsonProperty("sendingLocationId")
    @Schema(description = "GLN of Sending location (if location) or Supplier.")
    @Size(min = 13, max = 13)
    @NotNull
    public String sendingLocationId;

    @JsonProperty("sendSapCode")
    @Schema(description = "legacy site/supplier ID from SAP for applications not able to build GLN. if sendingLocationType = Location. Look for a segment where PARVW = 'LW' - mapped from PARTN.  if sendingLocationType= Supplier, then look in segment where E1EDKA1/PARVW = 'LF' and map PARTN.")
    @Size(max = 10)
    public String sendSapCode;

    @JsonProperty("supplierFactoryId")
    @Schema(description = "Id of supplying Factory Only if sendingLocationType = Supplier. Look for a segment where PARVW = 'ZF' - mapped from PARTN")
    @Size(min = 13, max = 13)
    public String supplierFactoryId;

    @JsonProperty("purchDept")
    @Schema(description = "currently POs can only be raised on a per dept basis, and this is used to define the department.Look for a segment where PARVW = 'AG' - mapped from PAGRU")
    @NotNull
    public String purchDept;

    @JsonProperty("timestamp")
    @Schema(description = "creation timestamp. Mao from concatenation of  EDI_DC40/CREDAT and EDI_DC40/CRETIM and add timezone reference")
    @NotNull
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant timestamp;

    @JsonProperty("initialOrderRef")
    @Schema(description = "Used to defined the id of the order demand that triggered the PO. This applies to all PO scenarios, including ones raised in SAP. A default of zero is set, if there is no initialOrderRef.")
    @NotNull
    @Indexed(name = "initialOrderRef_1", background = true)
    public String initialOrderRef = "0";

    @JsonProperty("initialOrderDate")
    @Schema(description = "Date initial order request was raised. A default of 0001-01-01 is set when no InitialOrder is set")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate initialOrderDate;

    @JsonProperty("receivingLocationType")
    @Schema(description = "Defines if the receiving party is a location or a customer. In SAP a PO and STO can only go to a location. Sales Orders go to customers, that are currently not on I0180")
    @NotNull
    public ReceivingLocationType receivingLocationType;

    @JsonProperty("receivingLocationId")
    @Schema(description = "GLN of receiving Site that is receiving the dispatched stock")
    @Size(min = 13, max = 13)
    @NotNull
    public String receivingLocationId;

    @JsonProperty("recSapCode")
    @Schema(description = "legacy site ID from SAP for applications not able to build GLN. look in segment where E1EDKA1/PARVW = 'WE' and map PARTN")
    @Size(max = 4)
    public String recSapCode;

    @JsonProperty("requestedDeliveryDate")
    @Schema(description = "Date of requested delivery to receiving site. Mapped from  first E1EDP01/E1EDP20/EDATU where E1EDP01/ACTION does not equal 003")
    @NotNull
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Indexed(name = "requestedDelivery_1", background = true)
    private LocalDate requestedDeliveryDate;

    @JsonProperty("fobDate")
    @Schema(description = "Date of requested FOB date. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_FOB_DATE")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate fobDate;

    @JsonProperty("forwardingAgentId")
    @Schema(description = "defines the forwading agent of the vendor. if segment where E1EDKA1/PARVW = 'SP' exists then map PARTN")
    public String forwardingAgentId;

    @JsonProperty("invoicingPartyId")
    @Schema(description = "defines the party the invoice should be raised to of the vendor. if segment where E1EDKA1/PARVW = 'RS' exists then map PARTN ")
    public String invoicingPartyId;

    @JsonProperty("orderingPartyId")
    @Schema(description = "defines the party where the order should be sent to if using this location.   if segment where E1EDKA1/PARVW = 'BA' exists then map PARTN")
    public String orderingPartyId;

    @JsonProperty("rtmPartyId")
    @Schema(description = "defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'ZR' exists then map PARTN ")
    public String rtmPartyId;

    @JsonProperty("reprocessorPartyId")
    @Schema(description = "defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'Z1' exists then map PARTN")
    public String reprocessorPartyId;

    @JsonProperty("shippingMethod")
    @Schema(description = "defines how the goods are shipped. Mapped from E1EDK01/Z1PR_GM_E1EDK01/ZZ_GM_SHIPMENT_METHOD where 1=Sea, 2=Rail, 3=Road, 4=Air, Z=SeaAir, else NotDefined")
    public ShippingMethod shippingMethod;

    @JsonProperty("lineItems")
    @Schema(description = "The contents of the PO. As this is a mandatory field, then it must be possible to have a quantity of zero, if looking to delete a line item")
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