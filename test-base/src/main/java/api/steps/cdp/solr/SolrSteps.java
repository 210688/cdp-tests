package api.steps.cdp.solr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.search.GeneralSearchRequest;
import models.cdp.search.SearchData;
import models.cdp.solr.CoresAndTypes;
import models.cdp.solr.SolrModel;
import org.assertj.core.api.Assertions;


import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.CatalogsEndpoint.CATALOGS_SOURCE_CODES;
import static data.endpoints.SearchEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.softAssertions;

public class SolrSteps {

    public static Response getSolrCores(int httpStatusCode) {
        return step("Получить информацию об списке имен ядер", () -> {
            Response response = givenServiceUser()
                    .get("catalogs-search/v1/solr/cores/names")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static CoresAndTypes getCoresAndTypes(int httpStatusCode) {
        return step("Получить список ядер и типов документов", () -> {
            Response response = givenServiceUser()
                    .get(SEARCH_CORES_TYPE_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CoresAndTypes.class);
        });
    }

    public static SolrModel checkGeneralSearch(int httpStatusCode) {
        return step("Проверить общий поиск", () -> {
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
                    .get(SEARCH_SOLR_ADMIN_LAST_UPDATE_DATA.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response generalSearchSolr(GeneralSearchRequest generalSearchData, int httpStatusCode) {
        return step("Осуществить общий поиск документов по заданному типу ядра", () -> {
            Response response = givenServiceUser()
                    .body(generalSearchData)
                    .post(GENERAL_SEARCH_IN_SOLR.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchQuerySolr(GeneralSearchRequest generalSearchData, int httpStatusCode) {
        return step("Запрос через синтаксис \"*БСА* AND *Лужники*\" подсистемы поиска DRONE", () -> {
            Response response = givenServiceUser()
                    .body(generalSearchData)
                    .post(QUERY_SEARCH_IN_SOLR.getUrl())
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
            Response response = givenServiceUser()
                    .post(SEARCH_CORES_TYPE_ENDPOINT.getUrl())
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

    public static Response searchDocumentsByTypeUserprofileAndIdentifier(int httpStatusCode) {
        return step("Поиск документов по типу \"USERPROFILE\" и идентификатору", () -> {
            String requestBody = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_BY_IDS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(SEARCH_V1_SOLR_BY_IDS.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response downloadReportOnSettingsOfDocumentType(String type, int httpStatusCode) {
        return step("Выгрузить отчет по настройкам типа документа \"EXTRAS_MANAGEMENT_USER-REG-REQUEST\"", () -> {
            Response response = givenServiceUser()
                    .get(SEARCH_V1_REPORT.getUrl() + type)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static String sanitize(String fileName) {
        step("Очистить название файла", () -> {
            String sanitized = fileName.replaceAll("[<>:\"/\\\\|?*]", "_").replace(":", "-");
            return sanitized;
        });
        return fileName.replaceAll("[<>:\"/\\\\|?*]", "_").replace(":", "-");
    }

    public static Response getListOfConfigurationErrors(int httpStatusCode) {
        return step("Получить список ошибок конфигурации", () -> {
            String url = String.format("%s/", SEARCH_V1_SOLR_ADMIN_ERRORS.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getListOfWarningsAboutMinorConfigurationErrors(int httpStatusCode) {
        return step("Получить список предупреждений о незначительных ошибках конфигурации", () -> {
            String url = String.format("%s/", SEARCH_V1_SOLR_ADMIN_WARNINGS.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response exportingTheApgrApgrApgrDirectory(String documentType, int httpStatusCode) {
        return step("Экспорт справочника APGR_APGR_APGR", () -> {
            String url = String.format("%s?documentType=%s", SEARCH_V1_SOLR_ADMIN_EXPORT_DICTIONARIES.getUrl(), documentType);
            Response response = givenAuthUser()
                    .accept("application/zip")
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}

