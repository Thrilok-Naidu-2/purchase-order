
package com.marksandspencer.webservice.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;


/**
 * used for any customer order specific information - e.g. text on a birthday cake.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "custOrderNumber",
        "outloadDate",
        "collectionDate",
        "celebrationDate",
        "custMessage"})
public class CustomerOrder {

    @JsonProperty("custOrderNumber")
    @Schema(description = "mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F11")
    @JsonPropertyDescription("mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F11")
    private String custOrderNumber;

    @JsonProperty("outloadDate")
    @Schema(description = "date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F07")
    @JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F07 ")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
    private LocalDate outloadDate;

    @JsonProperty("collectionDate")
    @Schema(description = "date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F14")
    @JsonPropertyDescription("date provided to customer for collection. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F14")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
    private LocalDate collectionDate;

    @JsonProperty("celebrationDate")
    @Schema(description = "date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F15")
    @JsonPropertyDescription("date of customer celebration. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F15")
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
    private LocalDate celebrationDate;

    @JsonProperty("custMessage")
    @Schema(description = "free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F16")
    @JsonPropertyDescription("free text message from customer. mapped from E1EDP01/E1EDPT1/E1EDPT2/TDLINE where E1EDP01/E1EDPT1/TDID = F16")
    @Size(max = 132)
    private String custMessage;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        CustomerOrder that = (CustomerOrder) o;

        return new EqualsBuilder()
                .append(custOrderNumber, that.custOrderNumber)
                .append(outloadDate, that.outloadDate)
                .append(collectionDate, that.collectionDate)
                .append(celebrationDate, that.celebrationDate)
                .append(custMessage, that.custMessage)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(custOrderNumber)
                .append(outloadDate)
                .append(collectionDate)
                .append(celebrationDate)
                .append(custMessage)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("custOrderNumber", custOrderNumber)
                .append("outloadDate", outloadDate)
                .append("collectionDate", collectionDate)
                .append("celebrationDate", celebrationDate)
                .append("custMessage", custMessage)
                .toString();
    }
}
