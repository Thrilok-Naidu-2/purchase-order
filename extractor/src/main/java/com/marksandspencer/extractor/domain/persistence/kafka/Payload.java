package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingSiteId;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.ShippingMethod;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;


/**
 * Purchase order meta data within event. Version 0.5
 */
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
		"fobDate",
		"forwardingAgentId",
		"invoicingPartyId",
		"orderingPartyId",
		"rtmPartyId",
		"reprocessorPartyId",
		"shippingMethod",
		"lineItems"})
public class Payload {

	@JsonProperty("orderNumber")
	@JsonPropertyDescription("This is the PO number mapped from E1EDK01/BELNR")
	@Size(max = 35)
	@NotNull
	private String orderNumber;

	@JsonProperty("orderType")
	@JsonPropertyDescription("This is the type of order mapped from E1EDK01/BSART, where if the first 2 chars are 'ZP' then PurchaseOrder and if the first 2 chars are 'ZS' then STO")
	@NotNull
	private OrderType orderType;

	@JsonProperty("msgType")
	@JsonPropertyDescription("This is the type of PO mapped from EDI_DC40/MESTYP ORDERS = create, ORDCHG = change. Delete is setting quantity to zero via a change")
	@NotNull
	private MsgType msgType;

	@JsonProperty("sendingLocationType")
	@JsonPropertyDescription("Determine if the Location refers to a site or supplier")
	@NotNull
	private SendingLocationType sendingLocationType;

	@JsonProperty("sendingLocation")
	@JsonPropertyDescription("GLN of Sending location (if location) or Supplier.")
	@Size(min = 13, max = 13)
	@NotNull
	private String sendingLocation;


	@JsonProperty("sendSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications not able to build GLN. Only if sendingLocationType = Location. Look for a segment where PARVW = 'LW' - mapped from PARTN")
	@Size(max = 4)
	private String sendSapSiteCode;

	@JsonProperty("supplierFactory")
	@JsonPropertyDescription("Id of supplying Factory Only if sendingLocationType = Supplier. Look for a segment where PARVW = 'ZF' - mapped from PARTN")
	@Size(min = 13, max = 13)
	private String supplierFactory;


	@JsonProperty("purchDept")
	@JsonPropertyDescription("currently POs can only be raised on a per dept basis, and this is used to define the department.Look for a segment where PARVW = 'AG' - mapped from PAGRU")
	@NotNull
	private String purchDept;

	@JsonProperty("timestamp")
	@JsonPropertyDescription("creation timestamp. Mao from concatenation of EDI_DC40/CREDAT and EDI_DC40/CRETIM and add timezone reference")
	@NotNull
	private String timestamp;

	@JsonProperty("initialOrderRef")
	@JsonPropertyDescription("Used to defined the id of the order demand that triggered the PO. This applies to all PO scenarios, including ones raised in SAP. A default of zero is set, if there is no initialOrderRef.")
	@NotNull
	private String initialOrderRef = "0";

	@JsonProperty("initialOrderDate")
	@JsonPropertyDescription("Date initial order request was raised. A default of 0000-00-00 is set when no InitialOrder is set")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	private String initialOrderDate = "0000-00-00";


	@JsonProperty("receivingSiteId")
	@JsonPropertyDescription("Defines if the receiving party is a location or a customer. In SAP a PO and STO can only go to a location. Sales Orders go to customers, that are currently not on I0180")
	@NotNull
	private ReceivingSiteId receivingSiteId;

	@JsonProperty("receivingSite")
	@JsonPropertyDescription("GLN of receiving Site that is receiving the dispatched stock ")
	@Size(min = 13, max = 13)
	@NotNull
	private String receivingSite;

	@JsonProperty("recSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications not able to build GLN. look in segment where E1EDKA1/PARVW = 'WE' and map PARTN")
	@Size(max = 4)
	private String recSapSiteCode;

	@JsonProperty("requestedDeliveryDate")
	@JsonPropertyDescription("Date of requested delivery to receiving site. Mapped from first E1EDP01/E1EDP20/EDATU where E1EDP01/ACTION does not equal 003")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	private String requestedDeliveryDate;

	@JsonProperty("fobDate")
	@JsonPropertyDescription("Date of requested FOB date. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_FOB_DATE")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private String fobDate;

	@JsonProperty("forwardingAgentId")
	@JsonPropertyDescription("defines the forwading agent of the vendor. if segment where E1EDKA1/PARVW = 'SP' exists then map PARTN")
	private String forwardingAgentId;

	@JsonProperty("invoicingPartyId")
	@JsonPropertyDescription("defines the party the invoice should be raised to of the vendor. if segment where E1EDKA1/PARVW = 'RS' exists then map PARTN ")
	private String invoicingPartyId;

	@JsonProperty("orderingPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if using this location. if segment where E1EDKA1/PARVW = 'BA' exists then map PARTN")
	private String orderingPartyId;

	@JsonProperty("rtmPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'ZR' exists then map PARTN ")
	private String rtmPartyId;

	@JsonProperty("reprocessorPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'Z1' exists then map PARTN ")
	private String reprocessorPartyId;

	@JsonProperty("shippingMethod")
	@JsonPropertyDescription("defines how the goods are shipped. Mapped from E1EDK01/Z1PR_GM_E1EDK01/ZZ_GM_SHIPMENT_METHOD where 1=Sea, 2=Rail, 3=Road, 4=Air, Z=SeaAir, else NotDefined")
	private ShippingMethod shippingMethod;

	@JsonProperty("lineItems")
	@JsonPropertyDescription("The contents of the PO. As this is a mandatroy field, then it must be possible to have a quantity of zero, if looking to delete a line item")
	@Valid
	@NotNull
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

	public String getSendingLocation() {
		return sendingLocation;
	}

	public void setSendingLocation(String sendingLocation) {
		this.sendingLocation = sendingLocation;
	}

	public String getSendSapSiteCode() {
		return sendSapSiteCode;
	}

	public void setSendSapSiteCode(String sendSapSiteCode) {
		this.sendSapSiteCode = sendSapSiteCode;
	}

	public String getSupplierFactory() {
		return supplierFactory;
	}

	public void setSupplierFactory(String supplierFactory) {
		this.supplierFactory = supplierFactory;
	}

	public String getPurchDept() {
		return purchDept;
	}

	public void setPurchDept(String purchDept) {
		this.purchDept = purchDept;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public String getInitialOrderRef() {
		return initialOrderRef;
	}

	public void setInitialOrderRef(String initialOrderRef) {
		this.initialOrderRef = initialOrderRef;
	}

	public String getInitialOrderDate() {
		return initialOrderDate;
	}

	public void setInitialOrderDate(String initialOrderDate) {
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

	public String getRecSapSiteCode() {
		return recSapSiteCode;
	}

	public void setRecSapSiteCode(String recSapSiteCode) {
		this.recSapSiteCode = recSapSiteCode;
	}

	public String getRequestedDeliveryDate() {
		return requestedDeliveryDate;
	}

	public void setRequestedDeliveryDate(String requestedDeliveryDate) {
		this.requestedDeliveryDate = requestedDeliveryDate;
	}

	public String getFobDate() {
		return fobDate;
	}

	public void setFobDate(String fobDate) {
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

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final Payload payload = (Payload) o;

		return new EqualsBuilder()
				.append(orderNumber, payload.orderNumber)
				.append(orderType, payload.orderType)
				.append(msgType, payload.msgType)
				.append(sendingLocationType, payload.sendingLocationType)
				.append(sendingLocation, payload.sendingLocation)
				.append(sendSapSiteCode, payload.sendSapSiteCode)
				.append(supplierFactory, payload.supplierFactory)
				.append(purchDept, payload.purchDept)
				.append(timestamp, payload.timestamp)
				.append(initialOrderRef, payload.initialOrderRef)
				.append(initialOrderDate, payload.initialOrderDate)
				.append(receivingSiteId, payload.receivingSiteId)
				.append(receivingSite, payload.receivingSite)
				.append(recSapSiteCode, payload.recSapSiteCode)
				.append(requestedDeliveryDate, payload.requestedDeliveryDate)
				.append(fobDate, payload.fobDate)
				.append(forwardingAgentId, payload.forwardingAgentId)
				.append(invoicingPartyId, payload.invoicingPartyId)
				.append(orderingPartyId, payload.orderingPartyId)
				.append(rtmPartyId, payload.rtmPartyId)
				.append(reprocessorPartyId, payload.reprocessorPartyId)
				.append(shippingMethod, payload.shippingMethod)
				.append(lineItems, payload.lineItems)
				.isEquals();
	}

	@Override
	public String toString() {
		return "Payload{"
				+ "orderNumber='" + orderNumber + '\''
				+ ", orderType=" + orderType
				+ ", msgType=" + msgType
				+ ", sendingLocationType=" + sendingLocationType
				+ ", sendingLocation='" + sendingLocation + '\''
				+ ", sendSapSiteCode='" + sendSapSiteCode + '\''
				+ ", supplierFactory='" + supplierFactory + '\''
				+ ", purchDept='" + purchDept + '\''
				+ ", timestamp=" + timestamp
				+ ", initialOrderRef='" + initialOrderRef + '\''
				+ ", initialOrderDate='" + initialOrderDate + '\''
				+ ", receivingSiteId=" + receivingSiteId
				+ ", receivingSite='" + receivingSite + '\''
				+ ", recSapSiteCode='" + recSapSiteCode + '\''
				+ ", requestedDeliveryDate='" + requestedDeliveryDate + '\''
				+ ", fobDate='" + fobDate + '\''
				+ ", forwardingAgentId='" + forwardingAgentId + '\''
				+ ", invoicingPartyId='" + invoicingPartyId + '\''
				+ ", orderingPartyId='" + orderingPartyId + '\''
				+ ", rtmPartyId='" + rtmPartyId + '\''
				+ ", reprocessorPartyId='" + reprocessorPartyId + '\''
				+ ", shippingMethod=" + shippingMethod
				+ ", lineItems=" + lineItems
				+ '}';
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(orderNumber)
				.append(orderType)
				.append(msgType)
				.append(sendingLocationType)
				.append(sendingLocation)
				.append(sendSapSiteCode)
				.append(supplierFactory)
				.append(purchDept)
				.append(timestamp)
				.append(initialOrderRef)
				.append(initialOrderDate)
				.append(receivingSiteId)
				.append(receivingSite)
				.append(recSapSiteCode)
				.append(requestedDeliveryDate)
				.append(fobDate)
				.append(forwardingAgentId)
				.append(invoicingPartyId)
				.append(orderingPartyId)
				.append(rtmPartyId)
				.append(reprocessorPartyId)
				.append(shippingMethod)
				.append(lineItems)
				.toHashCode();
	}
}