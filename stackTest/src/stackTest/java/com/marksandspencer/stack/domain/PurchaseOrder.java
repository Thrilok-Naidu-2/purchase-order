package com.marksandspencer.stack.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class PurchaseOrder {

    @JsonProperty("orderNumber")
    @Size(max = 35)
    @NotNull
    @Id
    public String orderNumber;


    @JsonProperty("messageId")
    @NotNull
    private String messageId;

    @JsonProperty("correlationId")
    private String correlationId;


    @JsonProperty("initialOrderRef")
    @NotNull
    public String initialOrderRef = "0";

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getInitialOrderRef() {
        return initialOrderRef;
    }

    public void setInitialOrderRef(String initialOrderRef) {
        this.initialOrderRef = initialOrderRef;
    }
}
