package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MorpherRequest {

    @JsonProperty("phrase")
    private String phrase;

    @JsonProperty("parsed")
    private String parsed;

    public MorpherRequest setPhrase(String phrase) {
        this.phrase = phrase;
        return this;
    }

    public MorpherRequest getParsed(String parsed) {
        this.parsed = parsed;
        return this;
    }
}