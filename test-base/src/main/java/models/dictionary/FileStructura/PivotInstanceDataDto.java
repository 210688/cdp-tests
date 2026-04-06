package models.dictionary.FileStructura;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PivotInstanceDataDto {
    private Boolean hasChanges;
    private String pivotInstanceGuid;
    private List<Integer> defaultRowsDataIndices;
    private List<ColumnData> columnsData;
    private List<StyleData> stylesData;
    private Object lockedCells;
    private Object unlockedCells;
    private Object addedRows;
    private Object isHierarchyEditableRows;
    private Object temporaryRows;
    private Object permissions;
    private Object pendingCells;

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ColumnData {
        private Integer column;
        private Object rowsDataIndices;
        private List<DataItem> data;
    }

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataItem {
        @JsonProperty("$type")
        private String type;

        @JsonProperty("$values")
        private List<FileLinkDto> values;
    }

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FileLinkDto {
        private String fileId;
        private String fileName;
        private String downloadLink;
        private List<Object> signs;
        private String uploadDate;
        private Integer size;
        private Object userName;
        private Object userLogin;
        private Object geo;
        private Object exif;
    }

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StyleData {
        private Integer row;
        private Integer column;
        private Boolean isChanged;
        private Boolean isExternalChanged;
        private String dataType;
        private String tooltip;
        private List<Object> styleIds;
        private Boolean isLocked;
        private String discriminator;
    }
}
