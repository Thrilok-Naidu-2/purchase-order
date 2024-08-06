package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;


@Document(collection = "#{@applicationConfig.getDataIntegrityCollectionName()}")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;


    @JsonProperty
    private String offset;

    @JsonProperty
    private long iDocCountInMongo;

    @JsonProperty
    private long iDocCountInSap;

    @JsonProperty
    private String interfaceType;

    @JsonProperty
    private List<String> missingIdocsInES;

    @JsonProperty
    private List<String> missingFoodPOsInES;

    @JsonProperty
    private List<String> missingCnHPOsInES;

    @JsonProperty
    private List<String> missingOtherPOsInES;

    @JsonProperty
    private List<String> purchaseOrderListInSap;


    @JsonProperty
    @Indexed(name = "lastUpdated_1", background = true)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Indexed(name = "lastUpdatedSource_1", background = true)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public long getiDocCountInMongo() {
        return iDocCountInMongo;
    }

    public void setiDocCountInMongo(long idocCountInMongo) {
        this.iDocCountInMongo = idocCountInMongo;
    }

    public long getiDocCountInSap() {
        return iDocCountInSap;
    }

    public void setiDocCountInSap(long idocCountInSap) {
        this.iDocCountInSap = idocCountInSap;
    }

    public String getInterfaceType() {
        return interfaceType;
    }

    public void setInterfaceType(String interfaceType) {
        this.interfaceType = interfaceType;
    }

    public List<String> getMissingIdocsInES() {
        return missingIdocsInES;
    }

    public void setMissingIdocsInES(List<String> missingIdocsInES) {
        this.missingIdocsInES = missingIdocsInES;
    }

    public List<String> getMissingFoodPOsInES() {
        return missingFoodPOsInES;
    }

    public void setMissingFoodPOsInES(List<String> missingFoodPOsInES) {
        this.missingFoodPOsInES = missingFoodPOsInES;
    }

    public List<String> getMissingCnHPOsInES() {
        return missingCnHPOsInES;
    }

    public void setMissingCnHPOsInES(List<String> missingCnHPOsInES) {
        this.missingCnHPOsInES = missingCnHPOsInES;
    }

    public List<String> getMissingOtherPOsInES() {
        return missingOtherPOsInES;
    }

    public void setMissingOtherPOsInES(List<String> missingOtherPOsInES) {
        this.missingOtherPOsInES = missingOtherPOsInES;
    }

    public List<String> getPurchaseOrderListInSap() {
        return purchaseOrderListInSap;
    }

    public void setPurchaseOrderListInSap(List<String> purchaseOrderListInSap) {
        this.purchaseOrderListInSap = purchaseOrderListInSap;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult{"
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", offset='" + offset + '\''
                + ", iDocCountInMongo='" + iDocCountInMongo + '\''
                + ", iDocCountInSap='" + iDocCountInSap + '\''
                + ", interfaceType='" + interfaceType + '\''
                + ", missingIdocsInES=" + missingIdocsInES + '\''
                + ", purchaseOrderListInSap=" + purchaseOrderListInSap + '\''
                + ", lastUpdated=" + lastUpdated + '\''
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }

}
