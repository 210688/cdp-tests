package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.DELETE_FILE_FROM_FILESTORE;

/** DSL удаления файла из файлового хранилища. */
public class FileDeleteDsl {

    private String fileId;
    private int expectedStatus = 200;

    public static FileDeleteDsl deleteFile() {
        return new FileDeleteDsl();
    }

    public FileDeleteDsl withFileId(String fileId) {
        this.fileId = fileId;
        return this;
    }

    public FileDeleteDsl expectStatus(int status) {
        this.expectedStatus = status;
        return this;
    }

    @Step("Удалить файл из хранилища")
    public Response execute() {
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException("fileId обязателен для удаления файла");
        }

        return givenAs()
                .when()
                .delete(DELETE_FILE_FROM_FILESTORE.getUrlWithParams(fileId))
                .then()
                .statusCode(expectedStatus)
                .extract()
                .response();
    }
}
