package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class MorpherRequest {

    @JsonProperty("phrase")
    private String phrase;

    @JsonProperty("parsed")
    private boolean parsed;

    public MorpherRequest setPhrase(String phrase) {
        this.phrase = phrase;
        return this;
    }
}