package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class ElementModelDictionary{

    @JsonProperty("settings")
    private Settings settings;

    @JsonProperty("hasPermissions")
    private Boolean hasPermissions;

    @JsonProperty("buttons")
    private List<Object> buttons;

    @JsonProperty("workflow")
    private Object workflow;

    @JsonProperty("topHeaderInstance")
    private TopHeaderInstance topHeaderInstance;

    @JsonProperty("canAddCalculationFormulas")
    private Boolean canAddCalculationFormulas;

    @JsonProperty("lockedCells")
    private Object lockedCells;

    @JsonProperty("formulas")
    private List<Object> formulas;

    @JsonProperty("pivotView")
    private PivotView pivotView;

    @JsonProperty("isSaveValidationRequired")
    private Boolean isSaveValidationRequired;

    @JsonProperty("objectType")
    private String objectType;

    @JsonProperty("stylesData")
    private List<Object> stylesData;

    @JsonProperty("metaData")
    private List<Object> metaData;

    @JsonProperty("instanceId")
    private String instanceId;

    @JsonProperty("isReadOnly")
    private Boolean isReadOnly;

    @JsonProperty("canClearData")
    private Boolean canClearData;

    @JsonProperty("unlockedCells")
    private Object unlockedCells;

    @JsonProperty("name")
    private String name;

    @JsonProperty("styles")
    private List<Object> styles;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("parameters")
    private List<Object> parameters;

    @JsonProperty("areDataEmbedded")
    private Boolean areDataEmbedded;

    @JsonProperty("leftHeaderInstance")
    private LeftHeaderInstance leftHeaderInstance;

    @JsonProperty("buildTimings")
    private List<Object> buildTimings;
}