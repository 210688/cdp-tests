package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record CatalogDoc(
        @JsonProperty("catalog") Catalog catalog,
        @JsonProperty("id") String id
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Catalog(
            @JsonProperty("code") Integer code,
            @JsonProperty("fullName") String fullName,
            @JsonProperty("technicalName") String technicalName,
            @JsonProperty("sourceCode") String sourceCode,
            @JsonProperty("shortName") String shortName,
            @JsonProperty("accountingObject") String accountingObject,
            @JsonProperty("keywords") String keywords,
            @JsonProperty("vid") String vid,
            @JsonProperty("type") String type,
            @JsonProperty("period") String period,
            @JsonProperty("hasGeo") Boolean hasGeo,
            @JsonProperty("categories") String categories,
            @JsonProperty("oiv") String oiv,
            @JsonProperty("cntActiveObj") String cntActiveObj,
            @JsonProperty("cntDelObj") String cntDelObj,
            @JsonProperty("cntError") String cntError,
            @JsonProperty("cntGeoError") String cntGeoError,
            @JsonProperty("sourceId") String sourceId,
            @JsonProperty("count") String count
    ) {
    }
}
