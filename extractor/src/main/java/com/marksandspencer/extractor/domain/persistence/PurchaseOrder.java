
package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingSiteId;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.ShippingMethod;
import com.marksandspencer.extractor.domain.persistence.kafka.LineItem;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"orderNumber",
		"orderType",
		"msgType",
		"sendingLocationType",
		"sendingLocation",
		"sendSapSiteCode",
		"supplierFactory",
		"purchDept",
		"timestamp",
		"initialOrderRef",
		"initialOrderDate",
		"receivingSiteId",
		"receivingSite",
		"recSapSiteCode",
		"requestedDeliveryDate",
		"pricingDate",
		"forwardingAgentId",
		"invoicingPartyId",
		"orderingPartyId",
		"rtmPartyId",
		"reprocessorPartyId",
		"shippingMethod",
		"lineItems"})

public class PurchaseOrder {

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

	@JsonProperty("sendSapSiteCode")
	private String sendSapSiteCode;

	@JsonProperty("supplierFactory")
	private String supplierFactory;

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

	@JsonProperty("recSapSiteCode")
	private String recSapSiteCode;

	@JsonProperty("requestedDeliveryDate")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate requestedDeliveryDate;

	@JsonProperty("pricingDate")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate pricingDate;

	@JsonProperty("forwardingAgentId")
	private String forwardingAgentId;

	@JsonProperty("invoicingPartyId")
	private String invoicingPartyId;

	@JsonProperty("orderingPartyId")
	private String orderingPartyId;

	@JsonProperty("rtmPartyId")
	private String rtmPartyId;

	@JsonProperty("reprocessorPartyId")
	private String reprocessorPartyId;

	@JsonProperty("shippingMethod")
	private ShippingMethod shippingMethod;

	@JsonProperty("lineItems")
	private List<LineItem> lineItems = null;

	@JsonProperty("messageId")
	private String messageId;

	@JsonProperty("correlationId")
	private String correlationId;

	@JsonProperty("createdTimestamp")
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant createdTimestamp;

	public String getOrderNumber() {
		return orderNumber;
	}

	public void setOrderNumber(final String orderNumber) {
		this.orderNumber = orderNumber;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(final OrderType orderType) {
		this.orderType = orderType;
	}

	public MsgType getMsgType() {
		return msgType;
	}

	public void setMsgType(final MsgType msgType) {
		this.msgType = msgType;
	}

	public SendingLocationType getSendingLocationType() {
		return sendingLocationType;
	}

	public void setSendingLocationType(final SendingLocationType sendingLocationType) {
		this.sendingLocationType = sendingLocationType;
	}

	public String getSendingLocation() {
		return sendingLocation;
	}

	public void setSendingLocation(final String sendingLocation) {
		this.sendingLocation = sendingLocation;
	}

	public String getSendSapSiteCode() {
		return sendSapSiteCode;
	}

	public void setSendSapSiteCode(final String sendSapSiteCode) {
		this.sendSapSiteCode = sendSapSiteCode;
	}

	public String getSupplierFactory() {
		return supplierFactory;
	}

	public void setSupplierFactory(final String supplierFactory) {
		this.supplierFactory = supplierFactory;
	}

	public String getPurchDept() {
		return purchDept;
	}

	public void setPurchDept(final String purchDept) {
		this.purchDept = purchDept;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(final Instant timestamp) {
		this.timestamp = timestamp;
	}

	public String getInitialOrderRef() {
		return initialOrderRef;
	}

	public void setInitialOrderRef(final String initialOrderRef) {
		this.initialOrderRef = initialOrderRef;
	}

	public LocalDate getInitialOrderDate() {
		return initialOrderDate;
	}

	public void setInitialOrderDate(final LocalDate initialOrderDate) {
		this.initialOrderDate = initialOrderDate;
	}

	public ReceivingSiteId getReceivingSiteId() {
		return receivingSiteId;
	}

	public void setReceivingSiteId(final ReceivingSiteId receivingSiteId) {
		this.receivingSiteId = receivingSiteId;
	}

	public String getReceivingSite() {
		return receivingSite;
	}

	public void setReceivingSite(final String receivingSite) {
		this.receivingSite = receivingSite;
	}

	public String getRecSapSiteCode() {
		return recSapSiteCode;
	}

	public void setRecSapSiteCode(final String recSapSiteCode) {
		this.recSapSiteCode = recSapSiteCode;
	}

	public LocalDate getRequestedDeliveryDate() {
		return requestedDeliveryDate;
	}

	public void setRequestedDeliveryDate(final LocalDate requestedDeliveryDate) {
		this.requestedDeliveryDate = requestedDeliveryDate;
	}

	public LocalDate getPricingDate() {
		return pricingDate;
	}

	public void setPricingDate(final LocalDate pricingDate) {
		this.pricingDate = pricingDate;
	}

	public String getForwardingAgentId() {
		return forwardingAgentId;
	}

	public void setForwardingAgentId(final String forwardingAgentId) {
		this.forwardingAgentId = forwardingAgentId;
	}

	public String getInvoicingPartyId() {
		return invoicingPartyId;
	}

	public void setInvoicingPartyId(final String invoicingPartyId) {
		this.invoicingPartyId = invoicingPartyId;
	}

	public String getOrderingPartyId() {
		return orderingPartyId;
	}

	public void setOrderingPartyId(final String orderingPartyId) {
		this.orderingPartyId = orderingPartyId;
	}

	public String getRtmPartyId() {
		return rtmPartyId;
	}

	public void setRtmPartyId(final String rtmPartyId) {
		this.rtmPartyId = rtmPartyId;
	}

	public String getReprocessorPartyId() {
		return reprocessorPartyId;
	}

	public void setReprocessorPartyId(final String reprocessorPartyId) {
		this.reprocessorPartyId = reprocessorPartyId;
	}

	public ShippingMethod getShippingMethod() {
		return shippingMethod;
	}

	public void setShippingMethod(final ShippingMethod shippingMethod) {
		this.shippingMethod = shippingMethod;
	}

	public List<LineItem> getLineItems() {
		return lineItems;
	}

	public void setLineItems(final List<LineItem> lineItems) {
		this.lineItems = lineItems;
	}

	public String getMessageId() {
		return messageId;
	}

	public void setMessageId(final String messageId) {
		this.messageId = messageId;
	}

	public String getCorrelationId() {
		return correlationId;
	}

	public void setCorrelationId(final String correlationId) {
		this.correlationId = correlationId;
	}

	public Instant getCreatedTimestamp() {
		return createdTimestamp;
	}

	public void setCreatedTimestamp(final Instant createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	@Override
	public String toString() {
		return "PurchaseOrder{" + "orderNumber='" + orderNumber + '\''
				+ ", orderType=" + orderType
				+ ", msgType=" + msgType
				+ ", sendingLocationType=" + sendingLocationType
				+ ", sendingLocation='" + sendingLocation + '\''
				+ ", sendSapSiteCode='" + sendSapSiteCode + '\''
				+ ", supplierFactory='" + supplierFactory + '\''
				+ ", purchDept='" + purchDept + '\''
				+ ", timestamp='" + timestamp + '\''
				+ ", initialOrderRef='" + initialOrderRef + '\''
				+ ", initialOrderDate='" + initialOrderDate + '\''
				+ ", receivingSiteId=" + receivingSiteId
				+ ", receivingSite='" + receivingSite + '\''
				+ ", recSapSiteCode='" + recSapSiteCode + '\''
				+ ", requestedDeliveryDate='" + requestedDeliveryDate + '\''
				+ ", pricingDate='" + pricingDate + '\''
				+ ", forwardingAgentId='" + forwardingAgentId + '\''
				+ ", invoicingPartyId='" + invoicingPartyId + '\''
				+ ", orderingPartyId='" + orderingPartyId + '\''
				+ ", rtmPartyId='" + rtmPartyId + '\''
				+ ", reprocessorPartyId='" + reprocessorPartyId + '\''
				+ ", shippingMethod=" + shippingMethod
				+ ", lineItems=" + lineItems
				+ ", messageId='" + messageId + '\''
				+ ", correlationId='" + correlationId + '\''
				+ ", createdTimestamp='" + createdTimestamp + '\''
				+ '}';
	}
}
