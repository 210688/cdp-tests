package models.dictionary.FileStructura;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LoadFileSResponse{

    @JsonProperty("stylesData")
    private List<StylesDataItem> stylesData;

    @JsonProperty("pendingCells")
    private Object pendingCells;

    @JsonProperty("columnsData")
    private List<ColumnsDataItem> columnsData;

    @JsonProperty("hasChanges")
    private Boolean hasChanges;

    @JsonProperty("lockedCells")
    private Object lockedCells;

    @JsonProperty("unlockedCells")
    private Object unlockedCells;

    @JsonProperty("permissions")
    private Object permissions;

    @JsonProperty("temporaryRows")
    private Object temporaryRows;

    @JsonProperty("isHierarchyEditableRows")
    private Object isHierarchyEditableRows;

    @JsonProperty("addedRows")
    private Object addedRows;

    @JsonProperty("pivotInstanceGuid")
    private String pivotInstanceGuid;

    @JsonProperty("defaultRowsDataIndices")
    private List<Integer> defaultRowsDataIndices;
}