package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class CatalogResponse {

    @JsonProperty("CatalogResponse")
    private List<CatalogResponseItem> catalogResponse;
}