
package com.marksandspencer.stack.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;


import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;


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
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private LocalDate outloadDate;

	@JsonProperty("collectionDate")
	@JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F14")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private LocalDate collectionDate;

	@JsonProperty("celebrationDate")
	@JsonPropertyDescription("date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F15")
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	private LocalDate celebrationDate;

	@JsonProperty("custMessage")
	@JsonPropertyDescription("free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F16")
	@Size(max = 132)
	private String custMessage;
}
