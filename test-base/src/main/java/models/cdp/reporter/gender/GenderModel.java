package models.cdp.reporter.gender;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class GenderModel{

    @JsonProperty("phrase")
    private String phrase;

    @JsonProperty("parsed")
    private Boolean parsed;
}