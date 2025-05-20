package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestParametr {

    @JsonProperty("phrase")
    private String phrase;

    public RequestParametr setPhrase(String phrase) {
        this.phrase = phrase;
        return this;
    }
}
