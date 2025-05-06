package models.cdp.rnip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RnipModel {
    @JsonProperty("message")
    private String message;

    public RnipModel setMessage(String message) {
        this.message = message;
        return this;
    }
}

