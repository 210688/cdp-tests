package api.steps.cdp.serviceGatawey;

import io.restassured.response.Response;
import ru.mos.smart.models.filestore.FilestoreData;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.enums.Endpoints.FILESTORE_GET_FILE;


public class ServiceGataweyApi {
    public static FilestoreData getFile(String fileId, String systemCode, int httpStatusCode) {
        return step("Получить файл", () -> {
            Response response = getAuthorizationToken()
                    .get(FILESTORE_GET_FILE.getUrl() + "/" + fileId + "?systemCode=" + systemCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }
}

