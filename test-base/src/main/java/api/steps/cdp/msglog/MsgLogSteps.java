package api.steps.cdp.msglog;

import io.restassured.response.Response;

import java.io.File;
import java.nio.file.Files;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.MSGLOG_EVENT_FIND_EVENTS;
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
}
