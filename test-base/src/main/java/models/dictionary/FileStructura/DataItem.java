package models.dictionary.FileStructura;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DataItem{

    @JsonProperty("$values")
    private List<ValuesItem> values;

    @JsonProperty("$type")
    private String type;
}