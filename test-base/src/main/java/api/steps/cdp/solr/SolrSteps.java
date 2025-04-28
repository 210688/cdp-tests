package api.steps.cdp.solr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import ru.mos.smart.models.search.GeneralSearchRequest;
import ru.mos.smart.models.search.SearchData;
import ru.mos.smart.models.solr.CoresAndTypes;
import ru.mos.smart.models.solr.SolrModel;

import java.io.File;
import java.nio.file.Files;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.SEARCH_CORES_TYPE_ENDPOINT;
import static ru.mos.smart.data.endpoints.SearchEndpoint.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.data.enums.Endpoints.SEARCH_V1_SOLR_COMMON;
import static ru.mos.smart.utils.SoftAssertUtils.softAssertions;

public class SolrSteps {

    public static Response getSolrCores(int httpStatusCode) {
        return step("Получить информацию об списке имен ядер", () -> {
            Response response = getAuthorizationToken()
                    .get("catalogs-search/v1/solr/cores/names")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static CoresAndTypes getCoresAndTypes(int httpStatusCode) {
        return step("Получить список ядер и типов документов", () -> {
            Response response = getAuthorizationToken()
                    .get(SEARCH_CORES_TYPE_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CoresAndTypes.class);
        });
    }

    public static SolrModel checkGeneralSearch(int httpStatusCode) {
        return step("Проверить общий поиск", () -> {
            Response response = getAuthorizationToken()
                    .body("src/test/resources/filesForTest/solr")
                    .post(SEARCH_V1_SOLR_COMMON.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SolrModel.class);
        });
    }

    public static Response checkThatTheRequestForTheDateOfTheLastConfigurationUpdateIsReceived(int httpStatusCode) {
        return step("Проверить, что обновляется запрос даты последнего обновления конфигурации", () -> {
            Response response = getAuthorizationToken()
                    .get(SEARCH_SOLR_ADMIN_LAST_UPDATE_DATA.getPath())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response generalSearchSolr(GeneralSearchRequest generalSearchData, int httpStatusCode) {
        return step("Осуществить общий поиск документов по заданному типу ядра", () -> {
            Response response = getAuthorizationToken()
                    .body(generalSearchData)
                    .post(GENERAL_SEARCH_IN_SOLR.getPath())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchQuerySolr(GeneralSearchRequest generalSearchData, int httpStatusCode) {
        return step("Осуществить поиск через синтаксис подсистемы", () -> {
            Response response = getAuthorizationToken()
                    .body(generalSearchData)
                    .post(QUERY_SEARCH_IN_SOLR.getPath())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkAttrCores(CoresAndTypes coresAttr, String expectedId, String expectedCode, String expectedName) {
        step("Проверить аттрибуты", () -> {
            checkIdCores(coresAttr, expectedId);
            checkCodeCores(coresAttr, expectedCode);
            checkNameCores(coresAttr, expectedName);
        });
    }

    public static void checkIdCores(CoresAndTypes coresAttr, String expectedId) {
        step(format("Проверить, что ответ содержит 'id' '%s' ", expectedId), () -> {
            String actualId = coresAttr.getExtras_management().get(0).getId();
            softAssertions()
                    .assertThat(actualId)
                    .as("Проверка ID")
                    .withFailMessage("Ожидаемый id - %s, фактический - %s", expectedId, actualId)
                    .isEqualTo(expectedId);
        });
    }

    public static void checkCodeCores(CoresAndTypes coresAttr, String expectedCode) {
        step(format("Проверить, что ответ содержит 'code' '%s' ", expectedCode), () -> {
            String actualCode = coresAttr.getExtras_management().get(0).getCode();
            softAssertions()
                    .assertThat(actualCode)
                    .as("Проверка code")
                    .withFailMessage("Ожидаемый code - %s, фактический - %s", expectedCode, actualCode)
                    .isEqualTo(expectedCode);
        });
    }


    public static void checkNameCores(CoresAndTypes coresAttr, String expectedName) {
        step("Проверить, что в ответе содержится 'name' " + expectedName, () -> {
            String actualName = coresAttr.getExtras_management().get(0).getName();
            softAssertions()
                    .assertThat(actualName)
                    .as("Ожидаемое name - %s, фактическое - %s", expectedName, actualName)
                    .contains(expectedName);
        });
    }

    public static void checkMessageFromServer(SolrModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static SearchData searchV1SolrAdminCoresAndTypes(int httpStatusCode) {
        return step("Запрос списка ядер и типов документов через метод POST", () -> {
            Response response = getAuthorizationToken()
                    .post(SEARCH_CORES_TYPE_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SearchData.class);
        });
    }

    public static void checkMessageFromServer(SearchData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static void checkResponseNotNull(Response response) {
        step("Проверить, что ответ от сервера не равен null", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static void checkQuerySearch(Response response, String expectedResponse) {
        step("Проверить что приходит json от сервера, содержащий задачи учитывая фильтрацию поиска)", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode actualJson = mapper.readTree(response.asString());
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response searchDocumentsByTypeUserprofileAndIdentifier(int httpStatusCode) {
        return step("Поиск документов по типу \"USERPROFILE\" и идентификатору", () -> {
            String filePath = getDocumentValue("SEARCH_V1_SOLR_BY_IDS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .post(SEARCH_V1_SOLR_BY_IDS.getPath())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
