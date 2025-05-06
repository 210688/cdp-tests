package models.cdp.bus;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class BusData {
    @JsonProperty("exception")
    private String exception;

    @JsonProperty("userMessages")
    private List<String> userMessages;

    @JsonProperty("stackTrace")
    private List<String> stackTrace;

    @JsonProperty("message")
    private String message;

    @JsonProperty("document")
    private String document;

    @JsonProperty("description")
    private String description;

    @JsonProperty("status")
    private String status;


    public BusData setMessage(String message) {
        this.message = message;
        return this;
    }

    public BusData setDocument(String document) {
        this.document = document;
        return this;
    }

    public BusData setStatus(String status) {
        this.status = status;
        return this;

    }
}

