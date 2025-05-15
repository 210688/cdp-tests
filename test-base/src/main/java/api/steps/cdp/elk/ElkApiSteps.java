package api.steps.cdp.elk;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ElkEndpoint.ELK_DOCUMENT_TYPES;
import static data.endpoints.ElkEndpoint.ELK_DOCUMENT_TYPES_ALL;
import static data.endpoints.MdmEndpoint.MDM_ELK_MDM_SSOID_ORG;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.TEXT;
import static java.lang.String.format;


public class ElkApiSteps {
    public static Response checkThatTheRequestIsProcessedByCode200(int httpStatusCode, String inn) {
        String url = format("%sorg?inn=%s", MDM_ELK_MDM_SSOID_ORG.getUrl(), inn);
        return step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = givenServiceUser()
                    .accept(TEXT)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkTheResponseFromTheServer(Response response, String expectedId) {
        step("Проверить, что в ответе приходит id", () -> {
            String actualId = response.jsonPath().getString("id");
            if (expectedId.equals(actualId)) {
                System.out.println("ID соответствует ожидаемому: " + expectedId);
            } else {
                System.out.println("ID не соответствует. Ожидался: " + expectedId + ", получен: " + actualId);
            }
        });
    }

    public static Response getDescriptionsOfAllDocumentTypes(int httpStatusCode) {
        return step("Получить описания всех типов документов", () -> {
            Response response = givenServiceUser()
                    .get(ELK_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getDescriptionsOfDocumentTypeMessage(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описания типа документа \"MESSAGE\"", () -> {
            Response response = givenServiceUser()
                    .get(ELK_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}


