package api.steps.cdp.serviceGatawey;

import io.restassured.response.Response;
import models.cdp.filestore.FilestoreData;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.FILESTORE_GET_FILE;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;



public class ServiceGataweyApi {
    public static FilestoreData getFile(String fileId, String systemCode, int httpStatusCode) {
        return step("Получить файл", () -> {
            Response response = givenServiceUser()
                    .get(FILESTORE_GET_FILE.getUrl() + "/" + fileId + "?systemCode=" + systemCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }
}

