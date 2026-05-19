package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;

import static api.steps.constructorForm2.filestorage.FileStorageUrlResolver.resolveGetFile;
import static api.steps.constructorForm2.filestorage.FileStorageUrlResolver.resolveGetFileAsBase64;
import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;

public class FileGetDsl {

    private String fileId;
    private int expectedStatus = 200;

    public static FileGetDsl getFile() {
        return new FileGetDsl();
    }

    public static FileGetDsl getFileAsBase64() {
        return new FileGetDsl();
    }

    public FileGetDsl withFileId(String fileId) {
        this.fileId = fileId;
        return this;
    }

    public FileGetDsl expectStatus(int status) {
        this.expectedStatus = status;
        return this;
    }

    @Step("Получение файла")
    public void execute() {
        givenAs()
                .when()
                .get(resolveGetFileUrl())
                .then()
                .statusCode(expectedStatus)
                .extract()
                .response();
    }

    @Step("Получение файла в формате base64")
    public String executeBase64() {
        return givenAs()
                .when()
                .get(resolveBase64Url())
                .then()
                .statusCode(expectedStatus)
                .extract()
                .asString();
    }

    private String resolveGetFileUrl() {
        return resolveGetFile(fileId);
    }

    private String resolveBase64Url() {
        return resolveGetFileAsBase64(fileId);
    }
}