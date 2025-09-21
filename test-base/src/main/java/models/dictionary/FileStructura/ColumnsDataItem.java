package models.dictionary.FileStructura;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ColumnsDataItem{

    @JsonProperty("data")
    private List<DataItem> data;

    @JsonProperty("column")
    private Integer column;

    @JsonProperty("rowsDataIndices")
    private Object rowsDataIndices;
}