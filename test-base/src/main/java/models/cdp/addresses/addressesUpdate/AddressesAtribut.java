package models.cdp.addresses.addressesUpdate;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressesAtribut {
    @JsonProperty("id")
    private String id;
    @JsonProperty("building")
    private BuildingUpdate building;

    public AddressesAtribut setId(String id) {
        this.id = id;
        return this;
    }

    public AddressesAtribut setBuilding(BuildingUpdate building) {
        this.building = building;
        return this;
    }
}
