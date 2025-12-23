package api.steps.cdp.msglog;

import io.restassured.response.Response;
import models.cdp.eventmanager.EventmanagerCrud;
import models.cdp.msglog.MsgLogMessageRoot;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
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

    public static MsgLogMessageRoot createAnEventInMslog(int httpStatusCode) {
        return step("Создать событие в MSGLOG", () -> {
            String url = String.format("%s/", MSGLOG_EVENT_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MSGLOG_EVENT_EVENT_RESPONSE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MsgLogMessageRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileMessageTypeIsCreated(MsgLogMessageRoot actualDocumentSend, String
            expectedFileMessageTypeSend) {
        step("Проверить, что создаётся messageType документа заданного типа" + expectedFileMessageTypeSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getMessageType();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileMessageTypeSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileMessageTypeSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileMessageLevelIsCreated(MsgLogMessageRoot actualDocumentSend, String
            expectedFileMessageLevelSend) {
        step("Проверить, что создаётся messageLevel документа заданного типа" + expectedFileMessageLevelSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getMessageLevel();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileMessageLevelSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileMessageLevelSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileSystemCodeIsCreated(MsgLogMessageRoot actualDocumentSend, String
            expectedFileSystemCodeSend) {
        step("Проверить, что создаётся systemCode документа заданного типа" + expectedFileSystemCodeSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getSystemCode();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileSystemCodeSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileSystemCodeSend);
        });
    }

    public static void verifyThatAnEventIsBeingCreatedInMsglog(MsgLogMessageRoot actualDocumentSend, String
            expectedFileMessageTypeSend, String expectedFileMessageLevelSend, String expectedFileSystemCodeSend) {
        step("Проверить, что создаётся событие в MSGLOG", () -> {
            checkThatAsubscriberCodeOfTheFileMessageTypeIsCreated(actualDocumentSend, expectedFileMessageTypeSend);
            checkThatAsubscriberCodeOfTheFileMessageLevelIsCreated(actualDocumentSend, expectedFileMessageLevelSend);
            checkThatAsubscriberCodeOfTheFileSystemCodeIsCreated(actualDocumentSend, expectedFileSystemCodeSend);
        });
    }
}
