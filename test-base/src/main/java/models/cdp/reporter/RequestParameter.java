package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestParameter {

    @JsonProperty("phrase")
    private String phrase;

    public RequestParameter setPhrase(String phrase) {
        this.phrase = phrase;
        return this;
    }
}
