package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class ElementsItem{

    @JsonProperty("settings")
    private Settings settings;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("dataType")
    private String dataType;

    @JsonProperty("columnOptions")
    private ColumnOptions columnOptions;

    @JsonProperty("hasHyperlinks")
    private Boolean hasHyperlinks;

    @JsonProperty("elementType")
    private String elementType;

    @JsonProperty("levels")
    private List<LevelsItem> levels;
}