package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class AddressesModel {
    @JsonProperty("id")
    private String id;
    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("code")
    private String code;

    public AddressesModel setID(String id) {
        this.id = id;
        return this;
    }

    public AddressesModel setDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public AddressesModel code(String code) {
        this.code = code;
        return this;
    }
}

