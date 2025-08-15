package models.cdp.dssign;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DssSignProfile(

        @JsonProperty("dssEnabled") Boolean dssEnabled,
        @JsonProperty("username") String username,
        @JsonProperty("providerId") int providerId

) {
}