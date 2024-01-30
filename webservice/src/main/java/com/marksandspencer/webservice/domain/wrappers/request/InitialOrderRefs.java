package com.marksandspencer.webservice.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "initialOrderRefs"
         })
public class InitialOrderRefs {

    @JsonProperty("initialOrderRefs")
    private List<String> InitialOrderRefs;

    public List<String> getInitialOrderRefs() {
        return InitialOrderRefs;
    }

    public void setInitialOrderRefs(List<String> initialOrderRefs) {
        this.InitialOrderRefs = initialOrderRefs;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final InitialOrderRefs that = (InitialOrderRefs) o;

        return new EqualsBuilder()
                .append(InitialOrderRefs, that.InitialOrderRefs)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(InitialOrderRefs)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "InitialOrderRefs{"
                + "initialOrderRefs=" + InitialOrderRefs
                + '}';
    }
}