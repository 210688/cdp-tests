package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class TransposeOptions{

    @JsonProperty("leftHeaderStyleId")
    private Object leftHeaderStyleId;

    @JsonProperty("takeHeaderNamesFromFirstColumns")
    private Object takeHeaderNamesFromFirstColumns;

    @JsonProperty("needTakeHeaderNamesFromFirstColumn")
    private Object needTakeHeaderNamesFromFirstColumn;

    @JsonProperty("enabled")
    private Boolean enabled;

    @JsonProperty("firstColumnWidth")
    private Integer firstColumnWidth;

    @JsonProperty("notFirstDefaultColumnWidth")
    private Integer notFirstDefaultColumnWidth;

    @JsonProperty("columnsOptions")
    private List<Object> columnsOptions;
}