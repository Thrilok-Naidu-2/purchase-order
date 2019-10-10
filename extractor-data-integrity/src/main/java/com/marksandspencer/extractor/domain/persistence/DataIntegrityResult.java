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
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;


@Document(collection = "#{@applicationConfig.getDataIntegrityCollectionName()}")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant startTime;

	@JsonProperty
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant endTime;

	@JsonProperty
	@Id
	private String sourceTransactionId;

	@JsonProperty
	private String offset;


	@JsonProperty
	private long iDocCountInMongo;

	@JsonProperty
	private long iDocCountInSap;

	@JsonProperty
	private String interfaceType;

	@JsonProperty
	private List<String> missingIdocsInEs;

	@JsonProperty
	private List<String> purchaseOrderListInES;

	@JsonProperty
	private List<String> purchaseOrderListInSap;


	@JsonProperty
	@Indexed(name = "lastUpdated_1")
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private Instant lastUpdated;

	@JsonProperty
	@LastModifiedDate
	@Indexed(name = "lastUpdatedSource_1")
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant lastUpdatedSource;

	public String getSourceTransactionId() {
		return sourceTransactionId;
	}

	public void setSourceTransactionId(final String sourceTransactionId) {
		this.sourceTransactionId = sourceTransactionId;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public void setStartTime(final Instant startTime) {
		this.startTime = startTime;
	}

	public Instant getEndTime() {
		return endTime;
	}

	public void setEndTime(final Instant endTime) {
		this.endTime = endTime;
	}

	public List<String> getMissingIdocsInEs() {
		return missingIdocsInEs;
	}

	public void setMissingIdocsInEs(List<String> missingIdocsInEs) {
		this.missingIdocsInEs = missingIdocsInEs;
	}

	public String getInterfaceType() {
		return interfaceType;
	}

	public void setInterfaceType(String interfaceType) {
		this.interfaceType = interfaceType;
	}


	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	public String getOffset() {
		return offset;
	}

	public void setOffset(final String offset) {
		this.offset = offset;
	}

	public long getiDocCountInMongo() {
		return iDocCountInMongo;
	}

	public void setiDocCountInMongo(final long iDocCountInMongo) {
		this.iDocCountInMongo = iDocCountInMongo;
	}

	public long getiDocCountInSap() {
		return iDocCountInSap;
	}

	public void setiDocCountInSap(final long iDocCountInSap) {
		this.iDocCountInSap = iDocCountInSap;
	}

	public List<String> getPurchaseOrderListInES() {
		return purchaseOrderListInES;
	}

	public void setPurchaseOrderListInES(List<String> purchaseOrderListInES) {
		this.purchaseOrderListInES = purchaseOrderListInES;
	}

	public List<String> getPurchaseOrderListInSap() {
		return purchaseOrderListInSap;
	}

	public void setPurchaseOrderListInSap(List<String> purchaseOrderListInSap) {
		this.purchaseOrderListInSap = purchaseOrderListInSap;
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
				+ ", missingIdocsInEs=" + missingIdocsInEs + '\''
				+ ", purchaseOrderListInES=" + purchaseOrderListInES + '\''
				+ ", purchaseOrderListInSap=" + purchaseOrderListInSap + '\''
				+ ", lastUpdated=" + lastUpdated + '\''
				+ ", lastUpdatedSource=" + lastUpdatedSource
				+ '}';
	}

}
