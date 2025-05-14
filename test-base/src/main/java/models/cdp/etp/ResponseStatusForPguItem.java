package models.cdp.etp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ResponseStatusForPguItem{

    @JsonProperty("id")
    private String id;
    @JsonProperty("document")
    private String document;
    @JsonProperty("messageType")
    private String messageType;
    @JsonProperty("messageLevel")
    private String messageLevel;
    @JsonProperty("groupId")
    private String groupId;
    @JsonProperty("systemCode")
    private String systemCode;
    @JsonProperty("messages")
    private List<Object> messages;
}