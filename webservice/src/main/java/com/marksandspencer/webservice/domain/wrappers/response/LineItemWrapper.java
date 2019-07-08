package com.marksandspencer.webservice.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.webservice.domain.enums.Season;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

import javax.validation.constraints.NotNull;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"season",
		"year"})
public class LineItemWrapper {

	@JsonProperty("productId")
	@JsonPropertyDescription("unique ID of the product. Mapped from E1EDP19/IDTNR where QUALF='001'")
	@NotNull
	@Indexed(name = "productId_1", background = true)
	private String productId;

	@JsonProperty("season")
	@JsonPropertyDescription("The selling super-season for the product ordered. SpringSumer or AutumnWinter. Fetch first 2 char E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON and \r\nIf SP then SpringSummer else if AU then AutumnWinter")
	private Season season;

	@JsonProperty("year")
	@JsonPropertyDescription("The selling year for the product ordered. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_SEASON_YEAR")
	private String year;

	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public Season getSeason() {
		return season;
	}

	public void setSeason(Season season) {
		this.season = season;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		LineItemWrapper lineItemWrapper = (LineItemWrapper) o;

		return new EqualsBuilder()
				.append(productId, lineItemWrapper.productId)

				.append(season, lineItemWrapper.season)
				.append(year, lineItemWrapper.year)

				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productId)

				.append(season)
				.append(year)

				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append(productId, productId)

				.append("season", season)
				.append("year", year)

				.toString();
	}

}
