package utils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class MorpherDataUtils {

    @JsonProperty("number")
    private int number;
    @JsonProperty("toCase")
    private String toCase;
    @JsonProperty("phrase")
    private String phrase;

    public MorpherDataUtils setNumber(int number) {
        this.number = number;
        return this;
    }

    public MorpherDataUtils setPhrase(String phrase) {
        this.phrase = phrase;
        return this;
    }

    public MorpherDataUtils setToCase(String toCase) {
        this.toCase = toCase;
        return this;
    }
}
