package api.steps.cdp.msglog;

import io.restassured.response.Response;
import ru.mos.smart.models.etp.EtpData;

import java.io.File;
import java.nio.file.Files;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.MQETPMV_ENDPOINT;
import static ru.mos.smart.data.endpoints.Endpoints.MSGLOG_EVENT_FIND_EVENTS;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;

public class MsgLogSteps {

    public static Response searchForMessagesOfTheGivenTypeRequestPguByJsonNodes(String messageType, int httpStatusCode) {
       return step("Поиск сообщений заданного типа \"REQUEST_PGU\" по узлам JSON", () -> {
            String filePath = getDocumentValue("MSGLOG_EVENT_FIND_EVENTS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .post(MSGLOG_EVENT_FIND_EVENTS + messageType)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
           return response;
        });
    }
}
