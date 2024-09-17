package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "custOrderNumber",
        "outloadDate",
        "collectionDate",
        "celebrationDate",
        "custMessage"})
public class CustomerOrderEventData {

    private String custOrderNumber;

    private LocalDate outloadDate;

    private LocalDate collectionDate;

    private LocalDate celebrationDate;

    private String custMessage;

    public String getCustOrderNumber() {
        return custOrderNumber;
    }

    public void setCustOrderNumber(String custOrderNumber) {
        this.custOrderNumber = custOrderNumber;
    }

}
