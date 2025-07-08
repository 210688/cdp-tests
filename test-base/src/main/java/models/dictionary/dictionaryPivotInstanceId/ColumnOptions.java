package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class ColumnOptions{

    @JsonProperty("allowChangeColumnValue")
    private Object allowChangeColumnValue;

    @JsonProperty("isReadOnly")
    private Object isReadOnly;

    @JsonProperty("singleValueColumn")
    private Object singleValueColumn;

    @JsonProperty("absentDictionariesOptions")
    private Object absentDictionariesOptions;

    @JsonProperty("displayDuplicatedValues")
    private Object displayDuplicatedValues;

    @JsonProperty("hyperlinkOptions")
    private Object hyperlinkOptions;

    @JsonProperty("width")
    private Object width;

    @JsonProperty("format")
    private Object format;

    @JsonProperty("duplicateValueOptions")
    private String duplicateValueOptions;

    @JsonProperty("imageType")
    private String imageType;

    @JsonProperty("dataControlOptions")
    private DataControlOptions dataControlOptions;
}