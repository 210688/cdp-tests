package models.cdp.dssign;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class UserAttributesResponse {

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("username")
    private String username;

    @JsonProperty("dssUsername")
    private String dssUsername;

    @JsonProperty("updatedAt")
    private String updatedAt;

    @JsonProperty("userMessages")
    private List<String> userMessages;
}