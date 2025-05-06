package models.cdp.dc;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Prefect(

        @JsonProperty("code")
        String code,

        @JsonProperty("name")
        String name
) {
}