
package com.marksandspencer.webservice.domain;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingSiteId;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.domain.enums.ShippingMethod;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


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

public class Payload {

	@JsonProperty("orderNumber")
	@JsonPropertyDescription("This is the PO number mapped from E1EDK01/BELNR")
	private String orderNumber;

	@JsonProperty("orderType")
	@JsonPropertyDescription("This is the type of order mapped from E1EDK01/BSART, where if the first 2 chars are 'ZP' then PurchaseOrder and if the first 2 chars are 'ZS' then STO")
	private OrderType orderType;

	@JsonProperty("msgType")
	@JsonPropertyDescription("This is the type of PO mapped from EDI_DC40/MESTYP ORDERS = create, ORDCHG = change. Delete is setting quantity to zero via a change")
	private MsgType msgType;

	@JsonProperty("sendingLocationType")
	@JsonPropertyDescription("Determine if the Location refers to a site or supplier. This is because we have not decided if a GLN would be used instead of a supplier. If the E1EDKA1/PARVW = LF exists then set to 'Supplier', if = xx exists then set to 'Location', else set to NotDefined")
	private SendingLocationType sendingLocationType;

	@JsonProperty("sendingLocation")
	@JsonPropertyDescription("GLN of Sending location (if location) or Supplier. if a Supplier, then look in segment where E1EDKA1/PARVW = 'LF' and map PARTN. If a Location then look for a segment where PARVW = 'LW' - mapped from PARTN after converting to GLN (lookup)")
	private String sendingLocation;

	@JsonProperty("sendSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications not able to build GLN. Only if sendingLocationType = Location. Look for a segment where PARVW = 'LW' - mapped from PARTN")
	private String sendSapSiteCode;

	@JsonProperty("supplierFactory")
	@JsonPropertyDescription("Id of supplying Factory Only if sendingLocationType = Supplier. Look for a segment where PARVW = 'ZF' - mapped from PARTN")
	private String supplierFactory;

	@JsonProperty("purchDept")
	@JsonPropertyDescription("currently POs can only be raised on a per dept basis, and this is used to define the department.Look for a segment where PARVW = 'AG' - mapped from PAGRU")
	private String purchDept;

	@JsonProperty("timestamp")
	@JsonPropertyDescription("creation timestamp. Mao from concatenation of  EDI_DC40/CREDAT and EDI_DC40/CRETIM and add timezone reference")
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant timestamp;

	@JsonProperty("initialOrderRef")
	@JsonPropertyDescription("Used to defined the id of the order demand that triggered the PO. Mapping E1EDP01/Z1PR_GM_E1EDP01/ZZ_ALLOC_NUM for JDA, what about quantum and other apps. why doesn't this use E1EDP01/E1EDP02/BELNR where E1EDP01/E1EDP02/QUALF='030'")
	private String initialOrderRef;

	@JsonProperty("initialOrderDate")
	@JsonPropertyDescription("Date initial order was raised. mapped from E1EDP01/Z1PR_GM_E1EDP01/ZZ_ALLOC_DT and in sime cases E1EDK03 (where IDDAT = '012')/DATUM - needs defining better. doesn't this use E1EDP01/E1EDP02/DATUM where E1EDP01/E1EDP02/QUALF='002'")
	private String initialOrderDate;

	@JsonProperty("receivingSiteId")
	@JsonPropertyDescription("Defines if the receiving party is a location or a customer. Where E1EDKA1/PARVW = WE, the if E1EDKA1/Z1PR_E1EDKA1_001/VLFKZ is 'A' or'B' then set to 'Location', If the E1EDKA1/Z1PR_E1EDKA1_001/VLFKZ is 'C' then set to 'Customer', else set to NotDefined")
	private ReceivingSiteId receivingSiteId;

	@JsonProperty("receivingSite")
	@JsonPropertyDescription("GLN of receiving Site. look in segment where E1EDKA1/PARVW = 'WE' and covert PARTN to a GLN ")
	private String receivingSite;

	@JsonProperty("recSapSiteCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications not able to build GLN. look in segment where E1EDKA1/PARVW = 'WE' and map PARTN")
	private String recSapSiteCode;

	@JsonProperty("requestedDeliveryDate")
	@JsonPropertyDescription("Date of requested delivery to receiving site. Mapped from  first E1EDP01/E1EDP20/EDATU where E1EDP01/ACTION does not equal 003")
	private String requestedDeliveryDate;

	@JsonProperty("pricingDate")
	@JsonPropertyDescription("Date at which the price was set. Mapped from ????. If the date provided is 0, then do not populate the field.")
	private String pricingDate;

	@JsonProperty("forwardingAgentId")
	@JsonPropertyDescription("defines the forwading agent of the vendor. if segment where E1EDKA1/PARVW = 'ZP' exists then map PARTN")
	private String forwardingAgentId;

	@JsonProperty("invoicingPartyId")
	@JsonPropertyDescription("defines the party the invoice should be raised to of the vendor. if segment where E1EDKA1/PARVW = 'RS' exists then map PARTN ")
	private String invoicingPartyId;

	@JsonProperty("orderingPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if using this location.   if segment where E1EDKA1/PARVW = 'BA' exists then map PARTN")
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
	private List<LineItem> lineItems = null;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("orderNumber")
	public String getOrderNumber() {
		return orderNumber;
	}

	@JsonProperty("orderNumber")
	public void setOrderNumber(String orderNumber) {
		this.orderNumber = orderNumber;
	}

	@JsonProperty("orderType")
	public OrderType getOrderType() {
		return orderType;
	}

	@JsonProperty("orderType")
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	@JsonProperty("msgType")
	public MsgType getMsgType() {
		return msgType;
	}

	@JsonProperty("msgType")
	public void setMsgType(MsgType msgType) {
		this.msgType = msgType;
	}

	@JsonProperty("sendingLocationType")
	public SendingLocationType getSendingLocationType() {
		return sendingLocationType;
	}

	@JsonProperty("sendingLocationType")
	public void setSendingLocationType(SendingLocationType sendingLocationType) {
		this.sendingLocationType = sendingLocationType;
	}

	@JsonProperty("sendingLocation")
	public String getSendingLocation() {
		return sendingLocation;
	}

	@JsonProperty("sendingLocation")
	public void setSendingLocation(String sendingLocation) {
		this.sendingLocation = sendingLocation;
	}

	@JsonProperty("sendSapSiteCode")
	public String getSendSapSiteCode() {
		return sendSapSiteCode;
	}

	@JsonProperty("sendSapSiteCode")
	public void setSendSapSiteCode(String sendSapSiteCode) {
		this.sendSapSiteCode = sendSapSiteCode;
	}

	@JsonProperty("supplierFactory")
	public String getSupplierFactory() {
		return supplierFactory;
	}

	@JsonProperty("supplierFactory")
	public void setSupplierFactory(String supplierFactory) {
		this.supplierFactory = supplierFactory;
	}

	@JsonProperty("purchDept")
	public String getPurchDept() {
		return purchDept;
	}

	@JsonProperty("purchDept")
	public void setPurchDept(String purchDept) {
		this.purchDept = purchDept;
	}

	@JsonProperty("timestamp")
	public Instant getTimestamp() {
		return timestamp;
	}

	@JsonProperty("timestamp")
	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	@JsonProperty("initialOrderRef")
	public String getInitialOrderRef() {
		return initialOrderRef;
	}

	@JsonProperty("initialOrderRef")
	public void setInitialOrderRef(String initialOrderRef) {
		this.initialOrderRef = initialOrderRef;
	}

	@JsonProperty("initialOrderDate")
	public String getInitialOrderDate() {
		return initialOrderDate;
	}

	@JsonProperty("initialOrderDate")
	public void setInitialOrderDate(String initialOrderDate) {
		this.initialOrderDate = initialOrderDate;
	}

	@JsonProperty("receivingSiteId")
	public ReceivingSiteId getReceivingSiteId() {
		return receivingSiteId;
	}

	@JsonProperty("receivingSiteId")
	public void setReceivingSiteId(ReceivingSiteId receivingSiteId) {
		this.receivingSiteId = receivingSiteId;
	}

	@JsonProperty("receivingSite")
	public String getReceivingSite() {
		return receivingSite;
	}

	@JsonProperty("receivingSite")
	public void setReceivingSite(String receivingSite) {
		this.receivingSite = receivingSite;
	}

	@JsonProperty("recSapSiteCode")
	public String getRecSapSiteCode() {
		return recSapSiteCode;
	}

	@JsonProperty("recSapSiteCode")
	public void setRecSapSiteCode(String recSapSiteCode) {
		this.recSapSiteCode = recSapSiteCode;
	}

	@JsonProperty("requestedDeliveryDate")
	public String getRequestedDeliveryDate() {
		return requestedDeliveryDate;
	}

	@JsonProperty("requestedDeliveryDate")
	public void setRequestedDeliveryDate(String requestedDeliveryDate) {
		this.requestedDeliveryDate = requestedDeliveryDate;
	}

	@JsonProperty("pricingDate")
	public String getPricingDate() {
		return pricingDate;
	}

	@JsonProperty("pricingDate")
	public void setPricingDate(String pricingDate) {
		this.pricingDate = pricingDate;
	}

	@JsonProperty("forwardingAgentId")
	public String getForwardingAgentId() {
		return forwardingAgentId;
	}

	@JsonProperty("forwardingAgentId")
	public void setForwardingAgentId(String forwardingAgentId) {
		this.forwardingAgentId = forwardingAgentId;
	}

	@JsonProperty("invoicingPartyId")
	public String getInvoicingPartyId() {
		return invoicingPartyId;
	}

	@JsonProperty("invoicingPartyId")
	public void setInvoicingPartyId(String invoicingPartyId) {
		this.invoicingPartyId = invoicingPartyId;
	}

	@JsonProperty("orderingPartyId")
	public String getOrderingPartyId() {
		return orderingPartyId;
	}

	@JsonProperty("orderingPartyId")
	public void setOrderingPartyId(String orderingPartyId) {
		this.orderingPartyId = orderingPartyId;
	}

	@JsonProperty("rtmPartyId")
	public String getRtmPartyId() {
		return rtmPartyId;
	}

	@JsonProperty("rtmPartyId")
	public void setRtmPartyId(String rtmPartyId) {
		this.rtmPartyId = rtmPartyId;
	}

	@JsonProperty("reprocessorPartyId")
	public String getReprocessorPartyId() {
		return reprocessorPartyId;
	}

	@JsonProperty("reprocessorPartyId")
	public void setReprocessorPartyId(String reprocessorPartyId) {
		this.reprocessorPartyId = reprocessorPartyId;
	}

	@JsonProperty("shippingMethod")
	public ShippingMethod getShippingMethod() {
		return shippingMethod;
	}

	@JsonProperty("shippingMethod")
	public void setShippingMethod(ShippingMethod shippingMethod) {
		this.shippingMethod = shippingMethod;
	}

	@JsonProperty("lineItems")
	public List<LineItem> getLineItems() {
		return lineItems;
	}

	@JsonProperty("lineItems")
	public void setLineItems(List<LineItem> lineItems) {
		this.lineItems = lineItems;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

}
