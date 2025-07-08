package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class LeftHeaderElementsCount{

    @JsonProperty("commonName")
    private Object commonName;

    @JsonProperty("localizedCommonName")
    private Object localizedCommonName;

    @JsonProperty("hideCommon")
    private Boolean hideCommon;

    @JsonProperty("dictionaries")
    private List<Object> dictionaries;
}