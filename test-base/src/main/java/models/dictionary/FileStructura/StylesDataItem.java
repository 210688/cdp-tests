package models.dictionary.FileStructura;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StylesDataItem{

    @JsonProperty("styleIds")
    private List<Object> styleIds;

    @JsonProperty("isChanged")
    private Boolean isChanged;

    @JsonProperty("isExternalChanged")
    private Boolean isExternalChanged;

    @JsonProperty("dataType")
    private String dataType;

    @JsonProperty("isLocked")
    private Boolean isLocked;

    @JsonProperty("column")
    private Integer column;

    @JsonProperty("tooltip")
    private String tooltip;

    @JsonProperty("row")
    private Integer row;

    @JsonProperty("discriminator")
    private String discriminator;
}