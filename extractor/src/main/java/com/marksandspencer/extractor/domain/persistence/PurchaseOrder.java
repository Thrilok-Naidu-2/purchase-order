package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.ShippingMethod;
import com.marksandspencer.extractor.domain.persistence.kafka.LineItem;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"orderNumber",
		"orderType",
		"msgType",
		"messageId",
		"correlationId",
		"createdTimestamp",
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
		"lineItems" })
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class PurchaseOrder {

	@JsonProperty("offset")
	private String offset;

	@JsonIgnore
	@LastModifiedDate
	private Instant lastUpdated;

	@JsonProperty("orderNumber")
	@Size(max = 35)
	@NotNull
	public String orderNumber;

	@JsonProperty("orderType")
	@NotNull
	public OrderType orderType;

	@JsonProperty("msgType")
	@NotNull
	public MsgType msgType;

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
	public Date timestamp;

	@JsonProperty("initialOrderRef")
	@NotNull
	public String initialOrderRef = "0";

	@JsonProperty("initialOrderDate")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	public String initialOrderDate = "0000-00-00";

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
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	public String requestedDeliveryDate;

	@JsonProperty("fobDate")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	public String fobDate;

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

}