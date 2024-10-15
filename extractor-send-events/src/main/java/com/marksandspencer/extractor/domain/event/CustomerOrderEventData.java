package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerOrderEventData {

    @JsonProperty("custOrderNumber")
    private String custOrderNumber;

    public String getCustOrderNumber() {
        return custOrderNumber;
    }

    public void setCustOrderNumber(String custOrderNumber) {
        this.custOrderNumber = custOrderNumber;
    }

}
