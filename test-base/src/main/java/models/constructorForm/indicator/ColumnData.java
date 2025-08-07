package models.constructorForm.indicator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ColumnData {

    @JsonProperty("column")
    private int column;

    @JsonProperty("rowsDataIndices")
    private List<Integer> rowsDataIndices;

    @JsonProperty("data")
    private List<Object> data;

    public ColumnData setColumn(int column) {
        this.column = column;
        return this;
    }

    public ColumnData setRowsDataIndices(List<Integer> rowsDataIndices) {
        this.rowsDataIndices = rowsDataIndices;
        return this;
    }

    public ColumnData setData(List<Object> data) {
        this.data = data;
        return this;
    }
}

