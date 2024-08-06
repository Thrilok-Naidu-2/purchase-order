package com.marksandspencer.webservice.domain.wrappers.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.springframework.data.domain.PageImpl;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "listing"})

@JsonRootName(value = "purchaseOrders")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("purchaseOrders")


public class PurchaseOrderListingWrapper {


    @JsonProperty("listing")
    private PageImpl<PurchaseOrder> listing;

    public PurchaseOrderListingWrapper() {
    }

    public PurchaseOrderListingWrapper(final PageImpl<PurchaseOrder> listing) {
        this.listing = listing;
    }

    public PageImpl<PurchaseOrder> getListing() {
        return this.listing;
    }


    public void setListing(final PageImpl<PurchaseOrder> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {

        if (listing != null) {
            return "PurchaseOrderListWrapper{"
                    + "listing=" + listing.toString() + this.getListing()
                    + '}';
        }
        return "";
    }


}
