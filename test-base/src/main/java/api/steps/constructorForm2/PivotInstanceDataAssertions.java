package api.steps.constructorForm2;

import io.qameta.allure.Step;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import org.assertj.core.api.SoftAssertions;

import java.util.UUID;

public class PivotInstanceDataAssertions {

    private final PivotInstanceDataDto actual;
    private final SoftAssertions softly = new SoftAssertions();

    private PivotInstanceDataAssertions(PivotInstanceDataDto actual) {
        this.actual = actual;
    }

    public static PivotInstanceDataAssertions assertThat(PivotInstanceDataDto actual) {
        return new PivotInstanceDataAssertions(actual);
    }

    @Step("Проверить ответ после записи файла в ячейку")
    public PivotInstanceDataAssertions hasUploadedFile(String expectedFileNamePattern) {
        softly.assertThat(actual)
                .as("Ответ записи файла в ячейку не должен быть null")
                .isNotNull();

        softly.assertThat(actual.getHasChanges())
                .as("hasChanges должен быть true после записи файла")
                .isTrue();

        assertValidUuid(
                actual.getPivotInstanceGuid(),
                "pivotInstanceGuid должен быть валидным UUID"
        );

        PivotInstanceDataDto.FileLinkDto uploadedFile = getUploadedFile();

        softly.assertThat(uploadedFile)
                .as("Файл должен присутствовать в ответе")
                .isNotNull();

        softly.assertThat(uploadedFile.getFileName())
                .as("Имя файла должно соответствовать шаблону")
                .matches(expectedFileNamePattern);

        assertValidUuid(
                uploadedFile.getFileId(),
                "fileId должен быть валидным UUID"
        );

        softly.assertThat(uploadedFile.getSize())
                .as("Размер файла должен быть положительным")
                .isGreaterThan(0);

        softly.assertThat(uploadedFile.getDownloadLink())
                .as("downloadLink должен соответствовать fileId")
                .isEqualTo("/api/file/" + uploadedFile.getFileId());

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }

    private void assertValidUuid(String value, String message) {
        softly.assertThatCode(() -> UUID.fromString(value))
                .as(message)
                .doesNotThrowAnyException();
    }

    private PivotInstanceDataDto.FileLinkDto getUploadedFile() {
        return actual.getColumnsData()
                .get(0)
                .getData()
                .get(0)
                .getValues()
                .get(0);
    }
}