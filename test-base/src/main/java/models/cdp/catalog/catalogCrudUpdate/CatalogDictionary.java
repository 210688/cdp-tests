package models.cdp.catalog.catalogCrudUpdate;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogDictionary {
    @JsonProperty("id")
    private String id;
    @JsonProperty("code")
    private Integer code;

    @JsonProperty("name")
    private String name;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("sourceId")
    private String sourceId;

    public CatalogDictionary setId(String id) {
        this.id = id;
        return this;
    }

    public CatalogDictionary setCode(Integer code) {
        this.code = code;
        return this;
    }

    public CatalogDictionary setName(String name) {
        this.name = name;
        return this;
    }

    public CatalogDictionary setTotal(Integer total) {
        this.total = total;
        return this;
    }

    public CatalogDictionary setSourceId(String sourceId) {
        this.sourceId = sourceId;
        return this;
    }
}
