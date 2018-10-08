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

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"envelopeVersion",
		"messageId",
		"correlationId",
		"createdTimestamp",
		"sequenceId",
		"sourceApplicationName",
		"interfaceId",
		"interfaceName",
		"securityClassification",
		"payloadName",
		"payloadKey",
		"payloadVersion",
		"batchMessageCount",
		"etag",
		"filter",
		"integrationExtension"})

public class Header {

	@JsonProperty("envelopeVersion")
	@JsonPropertyDescription("Version Id for the CME. Default 2.0")
	private Double envelopeVersion = 2.0D;

	@JsonProperty("messageId")
	@JsonPropertyDescription("A unique identifier of the payload data object provided by source application, Map from EDI_DC40/DOCNUM")
	private String messageId;

	@JsonProperty("correlationId")
	@JsonPropertyDescription("Sending application defined and used for correlating bi-directional transactions or related messages (it could be an alternative message ID - e.g. PO request number)")
	private String correlationId;

	@JsonProperty("createdTimestamp")
	@JsonPropertyDescription("The created timestamp is held to provide the timestamp when the data object is created by the sending application in milliseconds. Application creating the envelope must specify the time in GMT or include the time-zone e.g. 2002-05-30T09:30:10.342Z")
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant createdTimestamp;

	@JsonProperty("sequenceId")
	@JsonPropertyDescription("Running sequence number from the source system for this interface. Sequence number may be used by recipient systems to process messages in an order or report missing messages. There is no guarantee the messages will arrive in the same sequence")
	private String sequenceId;

	@JsonProperty("sourceApplicationName")
	@JsonPropertyDescription("Name of the sending application. This is a standardised system code")
	private String sourceApplicationName = "SAP";

	@JsonProperty("interfaceId")
	@JsonPropertyDescription("Interface or service unique identifier from iServer. In the event bus or publish pattern it will be the main (root) of the topic tree for publications")
	private String interfaceId = "I0180";

	@JsonProperty("interfaceName")
	@JsonPropertyDescription("Interface or service unique name from iServer. This defines the object definition and must be precise as drives the batchMessageCount and payloadId")
	private String interfaceName = "OutboundPOandSTO";

	@JsonProperty("securityClassification")
	@JsonPropertyDescription("Classification of the data sensitivity for the content. Note that the publishing system is responsible for encrypting or obfuscating the content in accordance to the security guidelines")
	private String securityClassification;

	@JsonProperty("payloadName")
	@JsonPropertyDescription("Name of the payload present in the message. This needs to align with the interface and should enable easy filtering for the consumer")
	private String payloadName;

	@JsonProperty("payloadKey")
	@JsonPropertyDescription("The business identifier or key for the message (say OrderId, productId etc). Leave blank if batch of messages. Map from E1EDK01/BELNR")
	private String payloadKey;

	@JsonProperty("payloadVersion")
	@JsonPropertyDescription("Version of the Data Contract payload present in the message. This must be the Data Contract version the source system is using to publish the message")
	private String payloadVersion;

	@JsonProperty("batchMessageCount")
	@JsonPropertyDescription("The number of individual, stand-alone data structures in the message based on InterfaceName. If the message contains a single record this value MUST be set to 1")
	private Double batchMessageCount = 1.0D;

	@JsonProperty("etag")
	@JsonPropertyDescription("Placeholder for Entity tag of HTTP. Can be used for cache validation or fingerprinting a record to see if the data has changed since last accessed. Leave empty unless cached HTTP request services are being implemented")
	private Etag etag;

	@JsonProperty("filter")
	@JsonPropertyDescription("CMEv2.0: Defines the filter schema")
	private Filter filter;

	@JsonProperty("integrationExtension")
	@JsonPropertyDescription("CMEv2.0: Extension container to be used for interface specific metadata. Integration extension will NOT be validated in the integration layer but will be audited as an XML segment. The child elements are free-format and unbounded")
	private IntegrationExtension integrationExtension;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("envelopeVersion")
	public Double getEnvelopeVersion() {
		return envelopeVersion;
	}

	@JsonProperty("envelopeVersion")
	public void setEnvelopeVersion(Double envelopeVersion) {
		this.envelopeVersion = envelopeVersion;
	}

	@JsonProperty("messageId")
	public String getMessageId() {
		return messageId;
	}

	@JsonProperty("messageId")
	public void setMessageId(String messageId) {
		this.messageId = messageId;
	}

	@JsonProperty("correlationId")
	public String getCorrelationId() {
		return correlationId;
	}

	@JsonProperty("correlationId")
	public void setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
	}

	@JsonProperty("createdTimestamp")
	public Instant getCreatedTimestamp() {
		return createdTimestamp;
	}

	@JsonProperty("createdTimestamp")
	public void setCreatedTimestamp(Instant createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	@JsonProperty("sequenceId")
	public String getSequenceId() {
		return sequenceId;
	}

	@JsonProperty("sequenceId")
	public void setSequenceId(String sequenceId) {
		this.sequenceId = sequenceId;
	}

	@JsonProperty("sourceApplicationName")
	public String getSourceApplicationName() {
		return sourceApplicationName;
	}

	@JsonProperty("sourceApplicationName")
	public void setSourceApplicationName(String sourceApplicationName) {
		this.sourceApplicationName = sourceApplicationName;
	}

	@JsonProperty("interfaceId")
	public String getInterfaceId() {
		return interfaceId;
	}

	@JsonProperty("interfaceId")
	public void setInterfaceId(String interfaceId) {
		this.interfaceId = interfaceId;
	}

	@JsonProperty("interfaceName")
	public String getInterfaceName() {
		return interfaceName;
	}

	@JsonProperty("interfaceName")
	public void setInterfaceName(String interfaceName) {
		this.interfaceName = interfaceName;
	}

	@JsonProperty("securityClassification")
	public String getSecurityClassification() {
		return securityClassification;
	}

	@JsonProperty("securityClassification")
	public void setSecurityClassification(String securityClassification) {
		this.securityClassification = securityClassification;
	}

	@JsonProperty("payloadName")
	public String getPayloadName() {
		return payloadName;
	}

	@JsonProperty("payloadName")
	public void setPayloadName(String payloadName) {
		this.payloadName = payloadName;
	}

	@JsonProperty("payloadKey")
	public String getPayloadKey() {
		return payloadKey;
	}

	@JsonProperty("payloadKey")
	public void setPayloadKey(String payloadKey) {
		this.payloadKey = payloadKey;
	}

	@JsonProperty("payloadVersion")
	public String getPayloadVersion() {
		return payloadVersion;
	}

	@JsonProperty("payloadVersion")
	public void setPayloadVersion(String payloadVersion) {
		this.payloadVersion = payloadVersion;
	}

	@JsonProperty("batchMessageCount")
	public Double getBatchMessageCount() {
		return batchMessageCount;
	}

	@JsonProperty("batchMessageCount")
	public void setBatchMessageCount(Double batchMessageCount) {
		this.batchMessageCount = batchMessageCount;
	}

	@JsonProperty("etag")
	public Etag getEtag() {
		return etag;
	}

	@JsonProperty("etag")
	public void setEtag(Etag etag) {
		this.etag = etag;
	}

	@JsonProperty("filter")
	public Filter getFilter() {
		return filter;
	}

	@JsonProperty("filter")
	public void setFilter(Filter filter) {
		this.filter = filter;
	}

	@JsonProperty("integrationExtension")
	public IntegrationExtension getIntegrationExtension() {
		return integrationExtension;
	}

	@JsonProperty("integrationExtension")
	public void setIntegrationExtension(IntegrationExtension integrationExtension) {
		this.integrationExtension = integrationExtension;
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
