package com.marksandspencer.webservice.domain.wrappers.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import org.springframework.data.domain.PageImpl;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@XmlType(propOrder = {
        "listing"
        })
@JsonRootName(value = "purchaseOrders")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("purchaseOrders")
@XmlRootElement(name = "purchaseOrders")

public class PurchaseOrderListWrapper {


    @JsonProperty("listing")
    private PageImpl<PurchaseOrderList> listing;

    public PurchaseOrderListWrapper() {
    }

    public PurchaseOrderListWrapper(final PageImpl<PurchaseOrderList> listing) {
        this.listing = listing;
    }

    public PageImpl<PurchaseOrderList> getListing() {
        return this.listing;
    }


    public void setListing(final PageImpl<PurchaseOrderList> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "PurchaseOrderListWrapper{"
                + "listing=" + listing.toString() + this.getListing()
                + '}';
    }


}
