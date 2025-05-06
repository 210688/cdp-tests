package models.cdp.cdpMain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record FormData(

        @JsonProperty("guid") String guid,
        @JsonProperty("code") String code,
        @JsonProperty("name") String name

) {
}