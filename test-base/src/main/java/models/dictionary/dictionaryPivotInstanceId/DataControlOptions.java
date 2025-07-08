package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class DataControlOptions{

    @JsonProperty("searchSettings")
    private Object searchSettings;

    @JsonProperty("component")
    private Object component;

    @JsonProperty("min")
    private Object min;

    @JsonProperty("expandedLevel")
    private Object expandedLevel;

    @JsonProperty("max")
    private Object max;

    @JsonProperty("format")
    private Object format;

    @JsonProperty("mask")
    private Object mask;
}