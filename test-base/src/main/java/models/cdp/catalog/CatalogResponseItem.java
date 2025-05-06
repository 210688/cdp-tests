package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CatalogResponseItem {

    @JsonProperty("virtual")
    private Boolean virtual;

    @JsonProperty("code")
    private String code;

    @JsonProperty("rootNodeClass")
    private String rootNodeClass;

    @JsonProperty("name")
    private String name;

    @JsonProperty("typeClass")
    private String typeClass;

    @JsonProperty("schemaName")
    private String schemaName;
}