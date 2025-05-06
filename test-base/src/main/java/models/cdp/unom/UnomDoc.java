package models.cdp.unom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record UnomDoc(
        @JsonProperty("address") Address address
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(
            @JsonProperty("unom") String unom,
            @JsonProperty("documentId") String documentId,
            @JsonProperty("fullAddress") String fullAddress,
            @JsonProperty("organization") String organization
    ) {
    }
}