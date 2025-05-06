package api.steps.cdp.management;

import io.restassured.response.Response;
import ru.mos.smart.models.management.ManagementAttribute;
import ru.mos.smart.models.management.ManagementDocument;

import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.Session;
import javax.mail.Store;
import java.io.File;
import java.util.Properties;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.MANAGEMENT_CRUD_PATCH_ID;
import static data.endpoints.Endpoints.MANAGEMENT_CRUD_UODATE;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;

public class ManagementApiSteps {
    public static Response updateDocumentDataOfAGivenTypeViaPartial(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное)", () -> {
            File requestMessage = new File(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(MANAGEMENT_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaPartialLdap(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное) с другим пареметром ldap", () -> {
            File requestMessage = new File(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_REQUEST_LDAP"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(MANAGEMENT_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ManagementAttribute updateDocumentOfSpecifiedTypeUserRegRequestFull(ManagementAttribute atributManagement, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"USER-REG-REQUEST\" (полное)", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", MANAGEMENT_CRUD_UODATE, anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(atributManagement)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ManagementAttribute.class);
        });
    }

    public static Response sendANoticeOfAccessRightsDenialInAccordanceWithTheRequest(String documentId, int httpStatusCode) {
        return step("Отправить уведомление об отказе в правах доступа в соответствии с заявкой", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_API_ACCESS_SEND_NOT, documentId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}


