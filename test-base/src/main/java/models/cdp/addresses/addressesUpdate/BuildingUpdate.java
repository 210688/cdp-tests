package models.cdp.addresses.addressesUpdate;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildingUpdate {

    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("unom")
    private String unom;

    public BuildingUpdate setDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public BuildingUpdate setUnom(String unom) {
        this.unom = unom;
        return this;
    }
}
