package ru.mos.smart.cdp.api;

import api.steps.cdp.msglog.MsgLogSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.msglog.MsgLogMessageRoot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("MSGLOG")
public class MsgLogTests {

    @Test
    @AllureId("25347")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("msglog"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Поиск сообщений заданного типа \"REQUEST_PGU\" по узлам JSON")
    @Description("Получить через поиск сообщения заданного типа \"REQUEST_PGU\" по узлам JSON \"json_data\"")
    void searchForMessagesOfTheGivenTypeRequestPguByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MSGLOG_EVENT_FIND_EVENTS_RESPONSE"));
        Response response = MsgLogSteps.searchForMessagesOfTheGivenTypeRequestPguByJsonNodes("REQUEST_PGU", SC_OK);
        checkJsonEquality("Получить через поиск сообщения заданного типа \"REQUEST_PGU\" по узлам JSON \"json_data\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("25345")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("msglog"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить одно событие набора сообщений")
    @Description("Проверить, что получаем одно событие набора сообщений")
    void getOneEvent() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MSGLOG_EVENT_EVENT_RESPONSE"));
        Response response = MsgLogSteps.getOneEvent(getDocumentValue("MSGLOG_EVENT_EVENT_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем одно событие набора сообщений",
                expectedResponse, response);
    }

    @Test
    @Comment(description = "На проде нельзя создвать события в MSGLOG")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25345")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("msglog"), @Tag("stage"), @Tag("preprod"), @Tag("onPreprodAndStageOnly"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Создать событие в MSGLOG")
    @Description("Проверить, что создаётся событие в MSGLOG")
    void createAnEventInMslog() {
        MsgLogMessageRoot actualDocumentSend = MsgLogSteps.createAnEventInMslog(SC_OK);
        MsgLogSteps.verifyThatAnEventIsBeingCreatedInMsglog(actualDocumentSend, getDocumentValue("MESSAGE_TYPE"),
                "INFO", getDocumentValue("SYSTEM_CODE"));
    }
}
