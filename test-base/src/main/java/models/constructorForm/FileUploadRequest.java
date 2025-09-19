package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FileUploadRequest {
    private List<Integer> column;
    private List<Integer> rowsDataIndices;
    private List<List<CellData>> data;

    @Data
    @Builder
    public static class CellData {
        private String fileName;
        private String downloadLink;
        private String fileId;
        private String uploadDate;
        private Integer size;
    }
}
