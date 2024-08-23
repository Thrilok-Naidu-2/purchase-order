package com.marksandspencer.webservice.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "etag"})
public class IntegrationExtension {

    @JsonProperty("etag")
    @Schema(description = "Placeholder for Entity tag of HTTP")
    @JsonPropertyDescription("Placeholder for Entity tag of HTTP")
    @Valid
    private Etag etag;

    public Etag getEtag() {
        return etag;
    }

    public void setEtag(Etag etag) {
        this.etag = etag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("etag", etag).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(etag).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof IntegrationExtension)) {
            return false;
        }
        IntegrationExtension rhs = ((IntegrationExtension) other);
        return new EqualsBuilder().append(etag, rhs.etag).isEquals();
    }

}