package api.steps.constructorForm2.filestorage;

import api.model.request.file.FileStorageRequest;
import api.model.response.file.ErrorResponse;
import helpers.constructorForm.UploadHttpClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;

import java.nio.file.Path;

import static helpers.constructorForm.UploadHttpClient.upload;

public class FileUploadDsl {

    private String storageType;
    private Path file;
    private String fileId;
    private int expectedStatus = 200;

    public static FileUploadDsl uploadFile() {
        return new FileUploadDsl();
    }

    public FileUploadDsl toStorage(String storageType) {
        this.storageType = storageType;
        return this;
    }

    public FileUploadDsl withFile(Path file) {
        this.file = file;
        return this;
    }

    public FileUploadDsl withFileId(String fileId) {
        this.fileId = fileId;
        return this;
    }

    public FileUploadDsl expectStatus(int expectedStatus) {
        this.expectedStatus = expectedStatus;
        return this;
    }

    @Step("Загрузить файл")
    public FileUploadResult execute() {
        return upload(resolveUrl(), file, expectedStatus, FileUploadResult.class);
    }

    @Step("Загрузить файл и получить ошибку")
    public ErrorResponse executeExpectError() {
        return executeRaw().as(ErrorResponse.class);
    }

    @Step("Загрузить файл и получить raw response")
    public Response executeRaw() {
        return upload(resolveUrl(), file, expectedStatus);
    }

    @Step("Загрузить без файла и получить ошибку")
    public ErrorResponse executeWithoutFileExpectError() {
        return UploadHttpClient.uploadWithoutFile(resolveUrl(), expectedStatus)
                .as(ErrorResponse.class);
    }

    @Step("Обновить файл")
    public void executeUpdate() {
        upload(resolveUpdateUrl(), file, expectedStatus);
    }

    private String resolveUrl() {
        return FileStorageUrlResolver.resolve(buildRequest());
    }

    private String resolveUpdateUrl() {
        return FileStorageUrlResolver.resolveUpdate(buildRequest());
    }

    private FileStorageRequest buildRequest() {
        String fileName = file == null ? null : file.getFileName().toString();

        return new FileStorageRequest(
                storageType,
                fileId,
                fileName
        );
    }
}
