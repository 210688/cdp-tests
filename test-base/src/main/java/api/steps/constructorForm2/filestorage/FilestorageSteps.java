package api.steps.constructorForm2.filestorage;

import api.model.response.file.ErrorResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import org.assertj.core.api.SoftAssertions;

import java.nio.file.Path;
import java.util.UUID;

import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_WITH_ID;
import static data.endpoints.ConstructorFormEndpoint.LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static helpers.constructorForm.UploadHelper.*;

public class FilestorageSteps {

    public static FileUploadResult loadFileInStorage(String storage, Path fileToUpload, int httpStatusCode) {
        String baseUrl = LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT.getUrlWithParams(storage);
        String url = joinUrl(baseUrl, fileToUpload.getFileName().toString());

        return doUpload(
                "Загрузить файл в хранилище",
                url,
                fileToUpload,
                httpStatusCode,
                FileUploadResult.class
        );
    }

    public static FileUploadResult addFileWithId(String storageType, String fileId, Path fileToUpload, int httpStatusCode) {
        String baseUrl = ADD_FILE_WITH_ID.getUrlWithParams(storageType, fileId);
        String url = joinUrl(baseUrl, fileToUpload.getFileName().toString());

        return doUpload(
                "Загрузить файл в хранилище с ID",
                url,
                fileToUpload,
                httpStatusCode,
                FileUploadResult.class
        );
    }

    public static ErrorResponse loadFileWithIdWithoutFile(String storageType, String fileId, String fileName, int httpStatusCode) {
        String baseUrl = ADD_FILE_WITH_ID.getUrlWithParams(storageType, fileId);
        String url = joinUrl(baseUrl, fileName);

        Response response = doUploadWithoutFile(
                "Попытка загрузить файл без formFile",
                url
        );

        checkStatusCode(response.statusCode(), httpStatusCode);
        return response.as(ErrorResponse.class);
    }

    public static ErrorResponse loadFileInStorageInvalid(String storage, Path fileToUpload, int httpStatusCode) {
        String baseUrl = LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT.getUrlWithParams(storage);
        String url = joinUrl(baseUrl, fileToUpload.getFileName().toString());

        return doUpload(
                "Загрузить файл в хранилище с невалидным storageType",
                url,
                fileToUpload,
                httpStatusCode,
                ErrorResponse.class
        );
    }

    @Step("Проверить, что файл успешно загружен")
    public static void assertFileUploaded(FileUploadResult response) {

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

    @Step("Проверить ошибку валидации storageType")
    public static void assertInvalidStorageType(ErrorResponse response) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getErrors())
                .as("Ответ должен содержать ошибки")
                .containsKey("storageType");

        softly.assertThat(response.getErrors().get("storageType"))
                .as("Ошибка должна содержать сообщение о невалидном значении")
                .anyMatch(error -> error.contains("not valid"));

        softly.assertAll();
    }

    @Step("Проверить ошибку валидации поля {field}")
    public static void assertValidationError(ErrorResponse response, String field) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getErrors())
                .as("Ответ должен содержать ошибки")
                .containsKey(field);

        softly.assertThat(response.getErrors().get(field))
                .as("Ошибка должна содержать сообщение о невалидном значении")
                .isNotEmpty();

        softly.assertAll();
    }
}
