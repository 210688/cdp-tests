package models.cdp.gatekeeperUi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class GatekeeperUi {

    public GatekeeperUi getUserError;
    @JsonProperty("exception")
    private String exception;

    @JsonProperty("userError")
    private List<String> userError;

    @JsonProperty("stackTrace")
    private List<String> stackTrace;

    @JsonProperty("message")
    private String message;

    @JsonProperty("error")
    private String error;

    public GatekeeperUi setError(String error) {
        this.error = error;
        return this;
    }
}







