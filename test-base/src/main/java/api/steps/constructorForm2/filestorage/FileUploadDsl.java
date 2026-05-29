package api.steps.constructorForm2.filestorage;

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

    public FileUploadDsl expectStatus(int status) {
        this.expectedStatus = status;
        return this;
    }

    @Step("Загрузить файл в хранилище")
    public FileUploadResult execute() {
        return upload(
                resolveUrl(),
                file,
                expectedStatus,
                FileUploadResult.class
        );
    }

    @Step("Загрузка файла с ожиданием ошибки")
    public ErrorResponse executeExpectError() {
        Response response = upload(
                resolveUrl(),
                file,
                expectedStatus
        );

        return response.as(ErrorResponse.class);
    }

    @Step("Загрузка без файла с ожиданием ошибки")
    public ErrorResponse executeExpectErrorWithoutFile() {
        Response response = UploadHttpClient.uploadWithoutFile(
                resolveUrl(),
                expectedStatus
        );

        return response.as(ErrorResponse.class);
    }

    @Step("Загрузка файла с ожиданием ошибки и возвратом raw response")
    public Response executeExpectErrorResponse() {
        return upload(
                resolveUrl(),
                file,
                expectedStatus
        );
    }

    @Step("Обновление файла")
    public Response executeUpdate() {
        return upload(
                resolveUpdateUrl(),
                file,
                expectedStatus
        );
    }

    private String resolveUrl() {
        return FileStorageUrlResolver.resolve(buildRequest());
    }

    private String resolveUpdateUrl() {
        return FileStorageUrlResolver.resolveUpdate(buildRequest());
    }

    private FileStorageRequest buildRequest() {
        String fileName = file != null
                ? file.getFileName().toString()
                : null;

        return new FileStorageRequest(
                storageType,
                fileId,
                file,
                fileName
        );
    }
}