package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.msglog.MsgLogSteps;
import ru.mos.smart.helpers.annotations.Layer;

import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonEquality;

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
    @Description("Получить черз поиск сообщения заданного типа \"REQUEST_PGU\" по узлам JSON \"json_data\"")
    void searchForMessagesOfTheGivenTypeRequestPguByJsonNodes() {
        String expectedResponse = readStringFromFile(getDocumentValue("MSGLOG_EVENT_FIND_EVENTS_RESPONSE"));
        Response response = MsgLogSteps.searchForMessagesOfTheGivenTypeRequestPguByJsonNodes("REQUEST_PGU", SC_OK);
        checkJsonEquality("Получить черз поиск сообщения заданного типа \"REQUEST_PGU\" по узлам JSON \"json_data\"",
                expectedResponse, response);
    }
}
