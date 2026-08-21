package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.GET_FILE;
import static data.endpoints.ConstructorFormEndpoint.GET_FILE_AS_BASE64;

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

    @Step("Получить файл")
    public Response execute() {
        validateFileId();

        return givenAs()
                .when()
                .get(GET_FILE.getUrlWithParams(fileId))
                .then()
                .log().all()
                .statusCode(expectedStatus)
                .extract()
                .response();
    }

    @Step("Получить файл в формате base64")
    public String executeBase64() {
        validateFileId();

        return givenAs()
                .when()
                .get(GET_FILE_AS_BASE64.getUrlWithParams(fileId))
                .then()
                .statusCode(expectedStatus)
                .extract()
                .asString();
    }

    private void validateFileId() {
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException("fileId обязателен для получения файла");
        }
    }
}
