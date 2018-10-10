
package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"custOrderNumber",
		"collectionDate",
		"celebrationDate",
		"custMessage"})

/**
 * used for any customer order specific information - e.g. text on a birthday cake
 */
public class CustomerOrder {

	@JsonProperty("custOrderNumber")
	@JsonPropertyDescription("mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String custOrderNumber;

	@JsonProperty("collectionDate")
	@JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String collectionDate;

	@JsonProperty("celebrationDate")
	@JsonPropertyDescription("date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String celebrationDate;

	@JsonProperty("custMessage")
	@JsonPropertyDescription("free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String custMessage;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("custOrderNumber")
	public String getCustOrderNumber() {
		return custOrderNumber;
	}

	@JsonProperty("custOrderNumber")
	public void setCustOrderNumber(String custOrderNumber) {
		this.custOrderNumber = custOrderNumber;
	}

	@JsonProperty("collectionDate")
	public String getCollectionDate() {
		return collectionDate;
	}

	@JsonProperty("collectionDate")
	public void setCollectionDate(String collectionDate) {
		this.collectionDate = collectionDate;
	}

	@JsonProperty("celebrationDate")
	public String getCelebrationDate() {
		return celebrationDate;
	}

	@JsonProperty("celebrationDate")
	public void setCelebrationDate(String celebrationDate) {
		this.celebrationDate = celebrationDate;
	}

	@JsonProperty("custMessage")
	public String getCustMessage() {
		return custMessage;
	}

	@JsonProperty("custMessage")
	public void setCustMessage(String custMessage) {
		this.custMessage = custMessage;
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
