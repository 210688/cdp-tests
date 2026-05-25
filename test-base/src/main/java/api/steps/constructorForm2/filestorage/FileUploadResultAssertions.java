package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import models.constructorForm.FileUploadResult;
import org.assertj.core.api.SoftAssertions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class FileUploadResultAssertions {

    private final FileUploadResult actual;
    private final SoftAssertions softly = new SoftAssertions();

    private FileUploadResultAssertions(FileUploadResult actual) {
        this.actual = actual;
    }

    public static FileUploadResultAssertions assertThat(FileUploadResult actual) {
        return new FileUploadResultAssertions(actual);
    }

    @Step("Проверить структуру ответа загрузки файла")
    public FileUploadResultAssertions hasValidStructure() {

        softly.assertThat(actual.getFileId())
                .as("fileId должен быть не пустым")
                .isNotBlank();

        softly.assertThatCode(() -> UUID.fromString(actual.getFileId()))
                .as("fileId должен быть валидным UUID")
                .doesNotThrowAnyException();

        softly.assertThat(actual.getFileUrl())
                .as("fileUrl должен соответствовать контракту")
                .isEqualTo("/api/file/" + actual.getFileId());

        return this;
    }

    @Step("Проверить, что fileId существует")
    public FileUploadResultAssertions hasFileId() {

        softly.assertThat(actual.getFileId())
                .as("fileId должен быть не пустым")
                .isNotBlank();

        return this;
    }

    @Step("Проверить, что fileId является UUID")
    public FileUploadResultAssertions hasValidUuidFileId() {

        softly.assertThatCode(() ->
                        UUID.fromString(actual.getFileId()))
                .as("fileId должен быть валидным UUID")
                .doesNotThrowAnyException();

        return this;
    }

    @Step("Проверить fileUrl")
    public FileUploadResultAssertions hasValidFileUrl() {

        softly.assertThat(actual.getFileUrl())
                .isEqualTo("/api/file/" + actual.getFileId());

        return this;
    }

    @Step("Проверить, что fileId совпадает с ожидаемым")
    public FileUploadResultAssertions hasFileId(String expectedFileId) {

        softly.assertThat(actual.getFileId())
                .as("fileId должен совпадать с переданным custom id")
                .isEqualTo(expectedFileId);

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }
}
