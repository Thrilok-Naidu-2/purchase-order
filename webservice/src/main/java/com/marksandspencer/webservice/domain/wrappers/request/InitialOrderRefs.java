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
    private List<String> initialOrderRefs;

    public List<String> getInitialOrderRefs() {
        return initialOrderRefs;
    }

    public void setInitialOrderRefs(List<String> initialOrderRefs) {
        this.initialOrderRefs = initialOrderRefs;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final InitialOrderRefs that = (InitialOrderRefs) o;

        return new EqualsBuilder()
                .append(initialOrderRefs, that.initialOrderRefs)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(initialOrderRefs)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "InitialOrderRefs{"
                + "initialOrderRefs=" + initialOrderRefs
                + '}';
    }
}