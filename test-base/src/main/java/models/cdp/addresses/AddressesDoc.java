package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonProperty;


public class AddressesDoc {

    @JsonProperty("name")
    String name;

    public String setName(String name) {
        this.name = name;
        return this.toString();
    }
}
