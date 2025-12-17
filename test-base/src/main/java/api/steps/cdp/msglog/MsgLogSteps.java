package api.steps.cdp.msglog;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static utils.FileUtils.readStringFromFile;

public class MsgLogSteps {

    public static Response searchForMessagesOfTheGivenTypeRequestPguByJsonNodes(String messageType, int httpStatusCode) {
        return step("Поиск сообщений заданного типа \"REQUEST_PGU\" по узлам JSON", () -> {
            String requestBody = readStringFromFile(getDocumentValue("MSGLOG_EVENT_FIND_EVENTS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(MSGLOG_EVENT_FIND_EVENTS.getUrl() + messageType)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getOneEvent(String eventId, int httpStatusCode) {
        return step("Получить одно событие набора сообщений", () -> {
            String url = String.format("%s/%s/", MSGLOG_EVENT_EVENT_ID.getUrl(), eventId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createAnEventInMslog(int httpStatusCode) {
        return step("Создать событие в MSGLOG", () -> {
            String url = String.format("%s/", MSGLOG_EVENT_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MSGLOG_EVENT_EVENT_RESPONSE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
