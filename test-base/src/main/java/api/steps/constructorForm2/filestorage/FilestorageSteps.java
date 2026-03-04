package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import org.assertj.core.api.SoftAssertions;
import utils.constructorFormUtils.MimeTypeResolver;

import java.nio.file.Path;
import java.util.UUID;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.ConstructorFormEndpoint.LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;

public class FilestorageSteps {

    public static FileUploadResult loadFileInStorage(String storage, Path fileToUpload, int httpStatusCode) {
        String url = LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT.getUrlWithParams(storage) + fileToUpload.getFileName();
        String mimeType = MimeTypeResolver.resolve(fileToUpload);

        return step("Загрузить файл в хранилище", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .contentType(MULTIPART)
                    .multiPart(
                            "formFile",
                            fileToUpload.toFile(),
                            mimeType
                    )
                    .post(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileUploadResult.class);
        });
    }

    @Step("Проверить, что файл успешно загружен")
    public static void validateUploadResponse(FileUploadResult response) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getFileId())
                .as("Файлу должен быть присвоен ID")
                .isNotBlank();

        softly.assertThat(UUID.fromString(response.getFileId()))
                .as("fileId должен быть валидным UUID")
                .isNotNull();

        softly.assertThat(response.getFileUrl())
                .as("URL файла должен быть /api/file/{fileId}")
                .isEqualTo("/api/file/" + response.getFileId());

        softly.assertAll();
    }
}
