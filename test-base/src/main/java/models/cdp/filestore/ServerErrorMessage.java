package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServerErrorMessage{

    @JsonProperty("exception")
    private String exception;

    @JsonProperty("userMessages")
    private List<String> userMessages;

    @JsonProperty("stackTrace")
    private List<String> stackTrace;

    @JsonProperty("message")
    private String message;

    @JsonProperty("supportCode")
    private String supportCode;
}