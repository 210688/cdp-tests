package models.cdp.catalog.catalogCrudUpdate;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogAttributs {
    @JsonProperty("id")
    private String id;
    @JsonProperty("dictionary")
    private CatalogDictionary dictionary;

    public CatalogAttributs setId(String id) {
        this.id = id;
        return this;
    }

    public CatalogAttributs setDictionary(CatalogDictionary dictionary) {
        this.dictionary = dictionary;
        return this;
    }
}
