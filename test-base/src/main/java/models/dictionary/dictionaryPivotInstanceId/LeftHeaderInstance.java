package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class LeftHeaderInstance{

    @JsonProperty("elementsCount")
    private Integer elementsCount;

    @JsonProperty("parentIndexes")
    private List<Object> parentIndexes;

    @JsonProperty("virtualRows")
    private Object virtualRows;

    @JsonProperty("autoFilters")
    private AutoFilters autoFilters;

    @JsonProperty("canClearLeftHeader")
    private Boolean canClearLeftHeader;

    @JsonProperty("lastChildIndexes")
    private List<Object> lastChildIndexes;

    @JsonProperty("stylesData")
    private List<Object> stylesData;

    @JsonProperty("metaData")
    private List<MetaDataItem> metaData;

    @JsonProperty("isFirstDictionaryAndHierarchyEditable")
    private List<Object> isFirstDictionaryAndHierarchyEditable;

    @JsonProperty("names")
    private Object names;

    @JsonProperty("temporaryRows")
    private Object temporaryRows;

    @JsonProperty("sortings")
    private List<Object> sortings;

    @JsonProperty("levels")
    private List<Object> levels;

    @JsonProperty("elementIndexesBeforeEditHierarchy")
    private List<Object> elementIndexesBeforeEditHierarchy;
}