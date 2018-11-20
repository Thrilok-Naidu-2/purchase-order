package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.builder.ToStringBuilder;

import javax.validation.constraints.Pattern;
import java.time.LocalDate;


/**
 * used for any customer order specific information - e.g. text on a birthday cake
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"custOrderNumber",
		"collectionDate",
		"celebrationDate",
		"custMessage"})
public class CustomerOrder {

	@JsonProperty("custOrderNumber")
	@JsonPropertyDescription("mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String custOrderNumber;

	@JsonProperty("collectionDate")
	@JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private LocalDate collectionDate;

	@JsonProperty("celebrationDate")
	@JsonPropertyDescription("date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private LocalDate celebrationDate;

	/**
	 * free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID =
	 */
	@JsonProperty("custMessage")
	@JsonPropertyDescription("free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = ")
	private String custMessage;

	public String getCustOrderNumber() {
		return custOrderNumber;
	}

	public void setCustOrderNumber(String custOrderNumber) {
		this.custOrderNumber = custOrderNumber;
	}

	public LocalDate getCollectionDate() {
		return collectionDate;
	}

	public void setCollectionDate(LocalDate collectionDate) {
		this.collectionDate = collectionDate;
	}

	public LocalDate getCelebrationDate() {
		return celebrationDate;
	}

	public void setCelebrationDate(LocalDate celebrationDate) {
		this.celebrationDate = celebrationDate;
	}

	public String getCustMessage() {
		return custMessage;
	}

	public void setCustMessage(String custMessage) {
		this.custMessage = custMessage;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("custOrderNumber", custOrderNumber)
				.append("collectionDate", collectionDate)
				.append("celebrationDate", celebrationDate)
				.append("custMessage", custMessage)
				.toString();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder()
				.append(custMessage).append(collectionDate)
				.append(custOrderNumber)
				.append(celebrationDate)
				.toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if ((other instanceof CustomerOrder) == false) {
			return false;
		}
		CustomerOrder rhs = ((CustomerOrder) other);
		return new EqualsBuilder()
				.append(custMessage, rhs.custMessage)
				.append(collectionDate, rhs.collectionDate)
				.append(custOrderNumber, rhs.custOrderNumber)
				.append(celebrationDate, rhs.celebrationDate)
				.isEquals();
	}

}