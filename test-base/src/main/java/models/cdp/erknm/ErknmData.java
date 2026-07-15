package models.cdp.erknm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ErknmData {
    @JsonProperty("exception")
    private String exception;

    @JsonProperty("userMessages")
    private List<String> userMessages;

    @JsonProperty("stackTrace")
    private List<String> stackTrace;

    @JsonProperty("message")
    private String message;

    @JsonProperty("message")
    public String message() {
        return null;
    }

}



