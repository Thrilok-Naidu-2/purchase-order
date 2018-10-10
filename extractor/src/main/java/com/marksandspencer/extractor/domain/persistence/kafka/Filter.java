package com.marksandspencer.extractor.domain.persistence.kafka;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"Level1",
		"Level2",
		"Level3"})

public class Filter {

	@JsonProperty("Level1")
	private String level1;

	@JsonProperty("Level2")
	private String level2;

	@JsonProperty("Level3")
	private String level3;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("Level1")
	public String getLevel1() {
		return level1;
	}

	@JsonProperty("Level1")
	public void setLevel1(String level1) {
		this.level1 = level1;
	}

	@JsonProperty("Level2")
	public String getLevel2() {
		return level2;
	}

	@JsonProperty("Level2")
	public void setLevel2(String level2) {
		this.level2 = level2;
	}

	@JsonProperty("Level3")
	public String getLevel3() {
		return level3;
	}

	@JsonProperty("Level3")
	public void setLevel3(String level3) {
		this.level3 = level3;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

}
