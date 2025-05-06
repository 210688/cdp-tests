package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogDocResponse{
    @JsonProperty("catalog")
    private Catalog catalog;
    @JsonProperty("id")
    private String id;
}

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class Catalog {
    @JsonProperty("sourceId")
    private String sourceId;

    @JsonProperty("period")
    private String period;

    @JsonProperty("code")
    private Integer code;

    @JsonProperty("cntDelObj")
    private Integer cntDelObj;

    @JsonProperty("keywords")
    private String keywords;

    @JsonProperty("count")
    private Integer count;

    @JsonProperty("fullName")
    private String fullName;

    @JsonProperty("cntActiveObj")
    private Integer cntActiveObj;

    @JsonProperty("cntError")
    private Integer cntError;

    @JsonProperty("type")
    private String type;

    @JsonProperty("technicalName")
    private String technicalName;

    @JsonProperty("vid")
    private String vid;

    @JsonProperty("sourceCode")
    private String sourceCode;

    @JsonProperty("hasGeo")
    private Boolean hasGeo;

    @JsonProperty("cntGeoError")
    private Integer cntGeoError;

    @JsonProperty("id")
    private String id;

    @JsonProperty("categories")
    private String categories;

    @JsonProperty("shortName")
    private String shortName;

    @JsonProperty("oiv")
    private String oiv;

    @JsonProperty("accountingObject")
    private String accountingObject;
}