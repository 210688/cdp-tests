package models.cdp.addresses.doc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateAddressDocument{

    @JsonProperty("address")
    private Address address;
    @JsonProperty("id")
    private String id;
    @JsonProperty("folderId")
    private String folderId;

    public CreateAddressDocument setAddress(Address address) {
        this.address = address;
        return this;
    }

    public CreateAddressDocument setId(String id) {
        this.id = id;
        return this;
    }

    public CreateAddressDocument setFolderId(String folderId) {
        this.folderId = folderId;
        return this;
    }
}