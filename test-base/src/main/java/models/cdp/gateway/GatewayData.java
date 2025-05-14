package models.cdp.gateway;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class GatewayData {

    @JsonProperty("exception")
    private String exception;

    @JsonProperty("stackTrace")
    private List<String> stackTrace;

    @JsonProperty("message")
    private String message;

    @JsonProperty("error")
    private String error;

    @JsonProperty("status")
    private String status;

    public GatewayData setError(String error) {
        this.error = error;
        return this;
    }
}