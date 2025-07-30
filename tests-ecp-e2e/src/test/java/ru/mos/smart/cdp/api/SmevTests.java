package ru.mos.smart.cdp.api;

import api.steps.cdp.smev.SmevApiSteps;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.smev.SmevModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.smev.SmevApiSteps.*;
import static data.enums.ResponseFromServer.JSON_PARSE_ERROR;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEqualityArray;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("SMEV")
public class SmevTests {

    @Test
    @AllureId("22021")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Получить список поддерживаемых типов запросов")
    @Description("Проверить, что при запросе приходит код 200 и список запросов")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("cdp")})
    void checkStatusRnip() {
        SmevApiSteps.checkListSmevDocuments(SC_OK);


    }

    @Test
    @AllureId("22022")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Создать запрос БР с телом со сваггера")
    @Description("Проверить, что при отправке запроса с телом со сваггера приходит - 400 код с ошибкой: JSON parse error")
    @Tags({@Tag("negative"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("cdp")})
    void executeRequestRequestsCreateWithIncorrectBody() {
        SmevModel errorMessage = SmevApiSteps.createBrRequest(SC_BAD_REQUEST);
        checkMessageFromServer(errorMessage, String.valueOf(JSON_PARSE_ERROR));
    }

    @Test
    @AllureId("22020")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Запросить список поддерживаемых типов запросов с методом POST")
    @Description("Проверить, что при отправке запроса с методом POST приходит 500 код c ошибкой: Request method 'POST' " +
            "not supported")
    @Tags({@Tag("negative"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("cdp")})
    void requestAListOfSupportedRequestTypesWithThePostMethod() {
        SmevModel errorMessage = getAListOfSupportedRequestTypesWithThePostMethod(SC_INTERNAL_SERVER_ERROR);
        checkMessageFromServer(errorMessage, "Request method 'POST' not supported");
    }

    @Test
    @OnPreprodAndStageOnly
    @AllureId("19913")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Прием входящего сообщения ПСО для getEgrnExtractRealty")
    @Description("Проверить, что приходят входящие сообщения ПСО для getEgrnExtractRealty")
    @Tags({@Tag("negative"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
    @Tag("platform")})
    void checkReceivingIncomingPsoMessageGetGrnExtractRealty() {
        SmevModel smevModel = getGetEgrnExtractRealtyMessage("getEgrnExtractRealty", "202410101208", SC_OK);
        String id = smevModel.getId();
        checkIdFromServer(smevModel, id);
    }

    @Test
    @AllureId("24484")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Постраничный поиск запросов БР")
    @Description("Проверить, что приходят ответе документы из базового регистра")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("flaky")})
    void pageByPageSearchOfBrQueries() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_FIND_PAGE_RESPONSE"));
        Response response = SmevApiSteps.pageByPageSearchOfBrQueries("10", "10", "requestDate,desc", SC_OK);
        checkJsonBlockEqualityArray("Проверить, что приходят ответе документы из базового регистра",
                expectedResponse,
                response,
                "id",
                getDocumentValue("SMEV_REQUESTS_FIND_PAGE_ID"));

    }
}
