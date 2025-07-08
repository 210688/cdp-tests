package models.dictionary.dictionaryPivotInstanceId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class StylesDataItem{

    @JsonProperty("styleIds")
    private List<Object> styleIds;

    @JsonProperty("isLocked")
    private Boolean isLocked;

    @JsonProperty("column")
    private Integer column;

    @JsonProperty("discriminator")
    private String discriminator;
}