package api.steps.cdp.smev;

import io.restassured.response.Response;
import models.cdp.smev.SmevModel;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.SmevEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;


public class SmevApiSteps {
    public static void checkListSmevDocuments(int httpStatusCode) {
        step("Получить список поддерживаемых типов запросов", () -> {
            Response response = givenServiceUser()
                    .get(SMEV_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static SmevModel createBrRequest(int httpStatusCode) {
        return step("Создать запрос БР", () -> {
            Response response = givenServiceUser()
                    .body("src/test/resources/filesForTest/smev")
                    .post(SMEV_REQUESTS_CREATE.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static void checkMessageFromServer(SmevModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static SmevModel getAListOfSupportedRequestTypesWithThePostMethod(int httpStatusCode) {
        return step("Получить список поддерживаемых типов запросов с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(SMEV_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static SmevModel getGetEgrnExtractRealtyMessage(String messageType, String messageId, int expectedHttpsStatusCode) {
        return step("Прием сообщения 'getEgrnExtractRealty' ", () -> {
            String xmlContent = readStringFromFile(getDocumentValue("EGRN_EXTRACT_REALTY_DATA"));
            Response response = givenServiceUser()
                    .body(xmlContent)
                    .post(SMEV_BUS_MESSAGE.getUrl() + "/{messageType}/{messageId}", messageType, messageId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpsStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static void checkIdFromServer(SmevModel smevModel, String expectedId) {
        step("Проверить, что приходят входящие сообщения ПСО для getEgrnExtractRealty" + expectedId, () -> {
            String actualId = smevModel.getId();
            assertThat(actualId)
                    .as("Ожидаемый id - %s, фактический - %s", expectedId, actualId)
                    .isEqualTo(expectedId);
        });
    }

    public static Response pageByPageSearchOfBrQueries(String page, String size, String sort, int httpStatusCode) {
        return step("Постраничный поиск запросов БР", () -> {
            String url = String.format("%s?page=%s&size=%s&sort=%s", SMEV_REQUESTS_FIND_PAGE.getUrl(), page, size, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getRequestTypeDataAndDescriptionsOfRequestSchemaParametersIncludedInServiceProperties(String requestTypeId, int httpStatusCode) {
        return step("Получить данные типа запроса и описания параметров схемы запроса, входящих в состав ServiceProperties", () -> {
            String url = String.format("%s/%s?includeSchemas=false", SMEV_REQUESTS_TYPES.getUrl(), requestTypeId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getBrRequestData(String requestId, int httpStatusCode) {
        return step("Получить данные запроса БР", () -> {
            String url = String.format("%s/%s", SMEV_REQUESTS.getUrl(), requestId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getListOfSupportedXmlQueryTypes(int httpStatusCode) {
        return step("Получить список поддерживаемых типов запросов XML", () -> {
            String url = String.format("%s/list?includeSchemas=true", SMEV_REQUESTS_TYPES_LIST.getUrl());
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getListOfSupportedOivProfiles(int httpStatusCode) {
        return step("Получить список поддерживаемых профилей ОИВ", () -> {
            String url = String.format("%s/", SMEV_REQUESTS_ORG_PROFILES.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response obtainHistoryOfDocumentIssuanceRequestStatusesFromTheBasicRegister(String requestId, int httpStatusCode) {
        return step("Получить историю статусов запроса на выдачу документов из Базового Регистра", () -> {
            String url = String.format("%s/%s/", SMEV_REQUESTS_STATUS.getUrl(), requestId + "/status");
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response pageByPageSearchOfBrQueriesWithFilter(String page, String size, String sort, int httpStatusCode) {
        return step("Постраничный поиск запросов БР с фильтром", () -> {
            String url = String.format("%s/page?page=%s&size=%s&sort=%s", SMEV_REQUESTS_FIND.getUrl(), page, size, sort);
            String requestBody = readStringFromFile(getDocumentValue("SMEV_REQUESTS_FIND_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response checkIfTheQueryTypeIsInTheDirectory(String requestTypeId, int httpStatusCode) {
        return step("Проверить наличие типа запроса в справочнике", () -> {
            String url = String.format("%s/%s/exists", SMEV_REQUEST_TYPES.getUrl(), requestTypeId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeAreReceivingTheQueryTypeInTheReferenceBook(Response response, String expectedValue) {
        step("Проверить, что получаем тип запроса в справочнике \"getTuMoek_10090\"", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должен приходить булевый параметр")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response checkReadinessToReceiveEtpmvMessagesOfTheSpecifiedType(String messageType, int httpStatusCode) {
        return step("Проверить готовность принимать сообщения ЕТПМВ указанного типа", () -> {
            String url = String.format("%s/%s/", SMEV_MGETPMV_MESSAGE.getUrl(), messageType);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response readingRequestParameterDescriptionsFromTheServicePropertiesXsdSchema(int httpStatusCode) {
        return step("Чтение описания параметров запроса из xsd-схемы ServiceProperties", () -> {
            String url = String.format("%s/", SMEV_REQUESTS_TYPES_PARAMS_PARSE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_PARAMS_PARSE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response readingXsdSchemaRequestParametersWithDefaultNamespaceOfComplexElementsFromServicePropertiesXsdSchema(int httpStatusCode) {
        return step("Чтение параметров запроса xsd-схемы с дефолтным namespace комплексных элементов из xsd-схемы ServiceProperties", () -> {
            String url = String.format("%s/", SMEV_REQUESTS_TYPES_XSD.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("SMEV_REQUESTS_TYPES_PARAMS_PARSE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
