package models.builders;

import models.constructorForm.FileUploadResult;
import models.dictionary.CellDataRow;
import models.dictionary.CellFileData;
import models.dictionary.CellPayload;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CellPayloadBuilder {
    private int column;
    private final List<Integer> rowsDataIndices = new ArrayList<>();
    private final List<List<CellFileData>> data = new ArrayList<>();
    private List<CellFileData> currentRow = new ArrayList<>();

    private CellPayloadBuilder() {}

    public static CellPayloadBuilder newPayload() {
        return new CellPayloadBuilder();
    }

    public CellPayloadBuilder withColumn(int column) {
        this.column = column;
        return this;
    }

    public CellPayloadBuilder withRowIndex(int index) {
        this.rowsDataIndices.add(index);
        this.currentRow = new ArrayList<>();
        this.data.add(currentRow);
        return this;
    }

    public CellPayloadBuilder withFile(FileUploadResult uploadResponse, File file) {
        CellFileData fileData = CellFileData.builder()
                .fileName(file.getName())
                .downloadLink("/api/file/" + uploadResponse.getFileId())
                .fileId(uploadResponse.getFileId())
                .uploadDate(LocalDate.now().toString())
                .size((int) file.length())
                .build();

        if (currentRow == null) {
            currentRow = new ArrayList<>();
            data.add(currentRow);
        }

        currentRow.add(fileData);
        return this;
    }

    public CellPayload build() {
        return CellPayload.builder()
                .column(column)
                .rowsDataIndices(new ArrayList<>(rowsDataIndices))
                .data(new ArrayList<>(data))
                .build();
    }

    public List<CellPayload> buildList() {
        return List.of(build());
    }
}
