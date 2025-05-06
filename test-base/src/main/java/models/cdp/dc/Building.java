package models.cdp.dc;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Building(

        @JsonProperty("type")
        String type,

        @JsonProperty("value")
        String value
) {
}