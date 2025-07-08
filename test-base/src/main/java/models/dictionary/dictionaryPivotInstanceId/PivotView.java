package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class PivotView{

    @JsonProperty("buttons")
    private List<Object> buttons;

    @JsonProperty("stylesTemplate")
    private List<Object> stylesTemplate;

    @JsonProperty("gridComponent")
    private Object gridComponent;

    @JsonProperty("areRowsColumnsNamesHidden")
    private Boolean areRowsColumnsNamesHidden;

    @JsonProperty("filters")
    private Filters filters;

    @JsonProperty("transposeOptions")
    private TransposeOptions transposeOptions;

    @JsonProperty("topHeaderStyleId")
    private Object topHeaderStyleId;

    @JsonProperty("emptyValueDisplayString")
    private Object emptyValueDisplayString;

    @JsonProperty("leftHeaderElementsCount")
    private LeftHeaderElementsCount leftHeaderElementsCount;

    @JsonProperty("disabledEvents")
    private List<Object> disabledEvents;

    @JsonProperty("isStylesTemplateEnabled")
    private Boolean isStylesTemplateEnabled;

    @JsonProperty("isReadOnly")
    private Boolean isReadOnly;

    @JsonProperty("disableRefreshWhenParameterChanged")
    private Boolean disableRefreshWhenParameterChanged;

    @JsonProperty("fixedColumn")
    private Object fixedColumn;

    @JsonProperty("pagingOptions")
    private Object pagingOptions;

    @JsonProperty("sortings")
    private List<Object> sortings;

    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("disableVirtualScroll")
    private Boolean disableVirtualScroll;

    @JsonProperty("isTopHeaderHidden")
    private Boolean isTopHeaderHidden;

    @JsonProperty("leftHeaderExpandedLevel")
    private Integer leftHeaderExpandedLevel;

    @JsonProperty("defaultRowPixelHeight")
    private Object defaultRowPixelHeight;

    @JsonProperty("maxRowsCount")
    private Object maxRowsCount;

    @JsonProperty("clientSettings")
    private Object clientSettings;
}