
package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;


/**
 * used for any customer order specific information - e.g. text on a birthday cake.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"custOrderNumber",
		"outloadDate",
		"collectionDate",
		"celebrationDate",
		"custMessage"})
public class CustomerOrder {

	@JsonProperty("custOrderNumber")
	@JsonPropertyDescription("mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F11")
	private String custOrderNumber;

	@JsonProperty("outloadDate")
	@JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F07 ")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private String outloadDate;

	@JsonProperty("collectionDate")
	@JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F14")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private String collectionDate;

	@JsonProperty("celebrationDate")
	@JsonPropertyDescription("date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F15")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private String celebrationDate;

	@JsonProperty("custMessage")
	@JsonPropertyDescription("free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F16")
	@Size(max = 132)
	private String custMessage;

	public String getCustOrderNumber() {
		return custOrderNumber;
	}

	@JsonProperty("custOrderNumber")
	public void setCustOrderNumber(String custOrderNumber) {
		this.custOrderNumber = custOrderNumber;
	}

	public String getOutloadDate() {
		return outloadDate;
	}

	public void setOutloadDate(String outloadDate) {
		this.outloadDate = outloadDate;
	}

	public String getCollectionDate() {
		return collectionDate;
	}

	public void setCollectionDate(String collectionDate) {
		this.collectionDate = collectionDate;
	}

	public String getCelebrationDate() {
		return celebrationDate;
	}

	public void setCelebrationDate(String celebrationDate) {
		this.celebrationDate = celebrationDate;
	}

	public String getCustMessage() {
		return custMessage;
	}

	public void setCustMessage(String custMessage) {
		this.custMessage = custMessage;
	}

}
