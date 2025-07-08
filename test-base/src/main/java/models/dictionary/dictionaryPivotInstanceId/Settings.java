package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class Settings{

    @JsonProperty("canAddNewElement")
    private Boolean canAddNewElement;

    @JsonProperty("stylesTemplate")
    private List<Object> stylesTemplate;

    @JsonProperty("isAutoSaveEnabled")
    private Boolean isAutoSaveEnabled;

    @JsonProperty("exportSettings")
    private List<Object> exportSettings;

    @JsonProperty("canDeleteElement")
    private Boolean canDeleteElement;

    @JsonProperty("isOnline")
    private Boolean isOnline;

    @JsonProperty("canChangeHierarchy")
    private Boolean canChangeHierarchy;

    @JsonProperty("allowsMultipleValues")
    private Boolean allowsMultipleValues;

    @JsonProperty("useAsOperandName")
    private Object useAsOperandName;

    @JsonProperty("showHierarchyIndent")
    private Boolean showHierarchyIndent;

    @JsonProperty("needFilteringValues")
    private Boolean needFilteringValues;

    @JsonProperty("showExpanders")
    private Boolean showExpanders;
}