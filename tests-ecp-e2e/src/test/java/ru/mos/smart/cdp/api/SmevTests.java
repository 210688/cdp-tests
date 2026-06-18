package ru.mos.smart.cdp.api;

import api.steps.cdp.smev.SmevApiSteps;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.smev.SmevModel;
import org.junit.jupiter.api.*;

import java.io.IOException;

import static api.steps.cdp.smev.SmevApiSteps.*;
import static data.enums.ResponseFromServer.JSON_PARSE_ERROR;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.*;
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
    @OnPreprodAndStageAndLcsOnly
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
    @Defect("https://itpm.mos.ru/browse/CDP-2149")
    @AllureId("24484")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Постраничный поиск запросов БР")
    @Description("Проверить, что приходят ответе документы из базового регистра")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("defect")})
    void pageByPageSearchOfBrQueries() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_FIND_PAGE_RESPONSE"));
        Response response = SmevApiSteps.pageByPageSearchOfBrQueries("10", "10", "requestDate,desc", SC_OK);
        checkJsonBlockEqualityAttributes("Проверить, что приходят ответе документы из базового регистра",
                expectedResponse,
                response,
                "id",
                getDocumentValue("SMEV_REQUESTS_FIND_PAGE_ID"));
    }

    @Test
    @AllureId("24061")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить данные типа запроса и описания параметров схемы запроса, входящих в состав ServiceProperties")
    @Description("Проверить, что получаем данные типа запроса и описания параметров схемы запроса, входящих в состав ServiceProperties")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void getRequestTypeDataAndDescriptionsOfRequestSchemaParametersIncludedInServiceProperties() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_RESPONSE"));
        Response response = SmevApiSteps.getRequestTypeDataAndDescriptionsOfRequestSchemaParametersIncludedInServiceProperties
                ("getTuMoek_10090", SC_OK);
        checkJsonEquality("Проверить, что получаем данные типа запроса и описания параметров схемы запроса," +
                        " входящих в состав ServiceProperties",
                expectedResponse, response);
    }

    @Test
    @AllureId("23901")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить данные запроса БР")
    @Description("Проверить, что получаем данные данные запроса БР")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void getBrRequestData() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_RESPONSE"));
        Response response = SmevApiSteps.getBrRequestData(getDocumentValue("SMEV_REQUESTS_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем данные данные запроса БР",
                expectedResponse, response);
    }

    @Test
    @AllureId("24489")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить список поддерживаемых типов запросов XML")
    @Description("Проверить, что получаем список поддерживаемых типов запросов XML")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void getListOfSupportedXmlQueryTypes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_LIST_RESPONSE"));
        Response response = SmevApiSteps.getListOfSupportedXmlQueryTypes(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список поддерживаемых типов запросов XML",
                expectedResponse,
                response,
                "id",
                getDocumentValue("SMEV_REQUESTS_TYPES_LIST_ID"));

    }

    @Test
    @AllureId("24487")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить список поддерживаемых профилей ОИВ")
    @Description("Проверить, что получаем список поддерживаемых профилей ОИВ данных запросов на выдачу документов из Базового Регистра")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void getListOfSupportedOivProfiles() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_ORG_PROFILES_RESPONSE"));
        Response response = SmevApiSteps.getListOfSupportedOivProfiles(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список поддерживаемых профилей ОИВ данных запросов на" +
                        " выдачу документов из Базового Регистра",
                expectedResponse, response,
                "code",
                getDocumentValue("SMEV_REQUESTS_ORG_PROFILES_CODE"));
    }

    @Test
    @AllureId("24480")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить историю статусов запроса на выдачу документов из Базового Регистра")
    @Description("Проверить, что получаем историю статусов запроса на выдачу документов из Базового Регистра")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void obtainHistoryOfDocumentIssuanceRequestStatusesFromTheBasicRegister() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_STATUS_RESPONSE"));
        Response response = SmevApiSteps.obtainHistoryOfDocumentIssuanceRequestStatusesFromTheBasicRegister(getDocumentValue
                ("SMEV_REQUESTS_STATUS_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем историю статусов запроса на выдачу документов из Базового Регистра",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2150")
    @AllureId("24485")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Постраничный поиск запросов БР с фильтром")
    @Description("Проверить, что получаем постраничный поиск запросов БР с фильтром")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("defect")})
    void pageByPageSearchOfBrQueriesWithFilter() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_FIND_RESPONSE"));
        Response response = SmevApiSteps.pageByPageSearchOfBrQueriesWithFilter("0", "10", "requestDate,desc", SC_OK);
        checkJsonBlockEqualityArray("Проверить, что получаем постраничный поиск запросов БР с фильтром",
                expectedResponse,
                response,
                "id",
                getDocumentValue("SMEV_REQUESTS_FIND_ID"));
    }

    @Test
    @AllureId("24488")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Проверить наличие типа запроса в справочнике")
    @Description("Проверить, что получаем тип запроса в справочнике \"getTuMoek_10090\"")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void checkIfTheQueryTypeIsInTheDirectory() {
        String expectedResponse = "true";
        Response response = SmevApiSteps.checkIfTheQueryTypeIsInTheDirectory("getTuMoek_10090", SC_OK);
        SmevApiSteps.verifyThatWeAreReceivingTheQueryTypeInTheReferenceBook(response, expectedResponse);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2138")
    @AllureId("24060")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Проверить готовность принимать сообщения ЕТПМВ указанного типа")
    @Description("Проверить, что получаем сообщения ЕТПМВ указанного типа")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("defect")})
    void checkReadinessToReceiveEtpmvMessagesOfTheSpecifiedType() {
        SmevApiSteps.checkReadinessToReceiveEtpmvMessagesOfTheSpecifiedType("!", SC_NOT_FOUND);
    }

    @Test
    @AllureId("24490")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Чтение описания параметров запроса из xsd-схемы ServiceProperties")
    @Description("Проверить, что получаем описания параметров запроса из xsd-схемы ServiceProperties")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void readingRequestParameterDescriptionsFromTheServicePropertiesXsdSchema() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_PARAMS_PARSE_RESPONSE"));
        Response response = SmevApiSteps.readingRequestParameterDescriptionsFromTheServicePropertiesXsdSchema(SC_OK);
        checkJsonEquality("Проверить, что получаем описания параметров запроса из xsd-схемы ServiceProperties",
                expectedResponse, response);
    }

    @Test
    @AllureId("24491")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Чтение параметров запроса xsd-схемы с дефолтным namespace комплексных элементов из xsd-схемы ServiceProperties")
    @Description("Проверить, что получаем параметры запроса xsd-схемы с дефолтным namespace комплексных элементов из xsd-схемы ServiceProperties")
    @Tags({@Tag("positive"), @Tag("smev"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    void readingXsdSchemaRequestParametersWithDefaultNamespaceOfComplexElementsFromServicePropertiesXsdSchema() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_XSD_RESPONSE"));
        Response response = SmevApiSteps.readingXsdSchemaRequestParametersWithDefaultNamespaceOfComplexElementsFromServicePropertiesXsdSchema(SC_OK);
        checkJsonEquality("Проверить, что получаем параметры запроса xsd-схемы с дефолтным namespace комплексных элементов из xsd-схемы ServiceProperties",
                expectedResponse, response);
    }
}
