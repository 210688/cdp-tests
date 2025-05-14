package models.cdp.mqetpmv;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MqetpmvModel {
    @JsonProperty("message")
    private String message;

    public MqetpmvModel setMessage(String message) {
        this.message = message;
        return this;
    }
}
