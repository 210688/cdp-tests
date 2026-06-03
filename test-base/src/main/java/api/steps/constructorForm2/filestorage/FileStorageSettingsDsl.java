package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.GET_DEFAULT_STORAGE_TYPE;

public class FileStorageSettingsDsl {

    private int expectedStatus = 200;

    public static FileStorageSettingsDsl getDefaultStorageType() {
        return new FileStorageSettingsDsl();
    }

    public FileStorageSettingsDsl expectStatus(int status) {
        this.expectedStatus = status;
        return this;
    }

    @Step("Получение default storage type")
    public String execute() {
        return givenAs()
                .when()
                .get(GET_DEFAULT_STORAGE_TYPE.getUrl())
                .then()
                .log().all()
                .statusCode(expectedStatus)
                .extract()
                .asString();
    }
}