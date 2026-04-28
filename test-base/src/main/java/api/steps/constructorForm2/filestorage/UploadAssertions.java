package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import models.constructorForm.FileUploadResult;
import org.assertj.core.api.SoftAssertions;

import java.util.UUID;

public class UploadAssertions {

    private final FileUploadResult response;
    private final SoftAssertions softly = new SoftAssertions();

    private UploadAssertions(FileUploadResult response) {
        this.response = response;
    }


    public static UploadAssertions assertThat(FileUploadResult response) {
        return new UploadAssertions(response);
    }

    @Step("Проверить ответ загрузки файла: {response.fileId}")
    public UploadAssertions isValid() {

        softly.assertThat(response.getFileId())
                .as("Файлу должен быть присвоен ID")
                .isNotBlank();

        softly.assertThatCode(() -> UUID.fromString(response.getFileId()))
                .as("fileId должен быть валидным UUID")
                .doesNotThrowAnyException();

        softly.assertThat(response.getFileUrl())
                .as("URL файла должен быть /api/file/{fileId}")
                .isEqualTo("/api/file/" + response.getFileId());

        return this;
    }

    public void all() {
        softly.assertAll();
    }
}
