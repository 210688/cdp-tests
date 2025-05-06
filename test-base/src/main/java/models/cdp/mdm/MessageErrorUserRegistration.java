package models.cdp.mdm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageErrorUserRegistration {

    @JsonProperty("userMessages")
    private List<String> userMessages;

    @JsonProperty("message")
    private String message;
    @JsonProperty("changeDate")
    private String changeDate;

    public MessageErrorUserRegistration setMessage(String message) {
        this.message = message;
        return this;
    }

    public MessageErrorUserRegistration setChangeDate() {
        this.changeDate = changeDate;
        return this;
    }
}