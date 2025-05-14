package models.cdp.dc;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Address(

        @JsonProperty("documentDate")
        String documentDate,

        @JsonProperty("unom")
        String unom,

        @JsonProperty("globalId")
        String globalId,

        @JsonProperty("house")
        House house,

        @JsonProperty("building")
        Building building,

        @JsonProperty("settlement")
        String settlement,

        @JsonProperty("geo")
        String geo,

        @JsonProperty("prefect")
        Prefect prefect,

        @JsonProperty("isDeleted")
        Boolean isDeleted,

        @JsonProperty("street")
        String street,

        @JsonProperty("district")
        District district,

        @JsonProperty("fullAddress")
        String fullAddress,

        @JsonProperty("documentId")
        String documentId
) {
}