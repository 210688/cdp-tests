package models.cdp.dc;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UnomDocsingItem(

        @JsonProperty("address")
        Address address,

        @JsonProperty("id")
        String id
) {
}