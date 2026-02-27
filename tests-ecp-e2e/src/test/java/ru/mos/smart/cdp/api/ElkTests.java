package ru.mos.smart.cdp.api;

import api.steps.cdp.elk.ElkApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.elk.ElkApiSteps.checkThatTheRequestIsProcessedByCode200;
import static api.steps.cdp.elk.ElkApiSteps.checkTheResponseFromTheServer;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("ELK")
public class ElkTests {
    @Test
    @AllureId("21318")
    @Defect({"https://itpm.mos.ru/browse/CDP-1476"})
    @Comment(description = "Не работает на stage и preprod, заведен дефект")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("elk"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("miss"), @Tag("defect")})
    @DisplayName("Поиск идентификатора СУДИР (SSO ID) юр. лица или ИП по ИНН и ОГРН (ОГРНИП)")
    @Description("Проверить, что запрос отрабатывает код 200")
    void searchForTheSsOIdOfALegalEntity() {
        String expectedId = "5a40d646-9e32-00a6-34b3-550d6e736106";
        final String inn = "5032271891";
        Response response = checkThatTheRequestIsProcessedByCode200(SC_OK, inn);
        checkTheResponseFromTheServer(response, expectedId);
    }

    @Test
    @AllureId("25138")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("elk"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить описания всех типов документов")
    @Description("Проверить, что приходят описания всех типов документов")
    void getDescriptionsOfAllDocumentTypes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ELK_DOCUMENT_TYPES_ALL"));
        Response response = ElkApiSteps.getDescriptionsOfAllDocumentTypes(SC_OK);
        checkJsonEquality("Проверить, что приходят описания всех типов документов",
                expectedResponse, response);
    }
    @Test
    @AllureId("25137")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("elk"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("miss")})
    @DisplayName("Получить описания типа документа \"MESSAGE\"")
    @Description("Проверить, что приходят описания типа документов \"MESSAGE\"")
    void getDescriptionsOfDocumentTypeMessage() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ELK_DOCUMENT_TYPES"));
        Response response = ElkApiSteps.getDescriptionsOfDocumentTypeMessage("MESSAGE", SC_OK);
        checkJsonEquality("Проверить, что приходят описания типа документов \"MESSAGE\"",
                expectedResponse,
                response);
    }
}
