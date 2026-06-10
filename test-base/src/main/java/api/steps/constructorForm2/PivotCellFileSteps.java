package api.steps.constructorForm2;

import io.qameta.allure.Step;
import models.builders.CellPayloadBuilder;
import models.constructorForm.FileUploadResult;
import models.dictionary.CellPayload;
import models.dictionary.FileStructura.PivotInstanceDataDto;

import java.io.File;
import java.util.List;

import static steps.ConstructorFormSteps.savePivotChanges;
import static steps.ConstructorFormSteps.writeFileToCell;

public final class PivotCellFileSteps {

    private PivotCellFileSteps() {
    }

    @Step("Добавить файл в ячейку справочника")
    public static PivotInstanceDataDto addFileToDictionaryCell(
            String pivotInstanceGuid,
            FileUploadResult uploadResult,
            File file
    ) {
        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResult, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(
                pivotInstanceGuid,
                payload,
                200
        );

        savePivotChanges(pivotInstanceGuid, 200);

        return response;
    }
}