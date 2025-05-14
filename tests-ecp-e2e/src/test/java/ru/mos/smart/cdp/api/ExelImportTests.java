package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.exelImport.ExelImportApiSteps;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.helpers.annotations.OnPreprodAndStageOnly;

import static api.steps.cdp.exelImport.ExelImportApiSteps.getDocumentTypes;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.api.steps.cdp.exelImport.ExelImportApiSteps.getDocumentTypes;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("EXELIMPORT")
public class ExelImportTests {
    @Test
    @AllureId("21138")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("exelimport"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить описание типа документа")
    @Description("Проверить, что приходит описание типа документа")
    void getDocumentTypeDescription() {
        String expectedResponse = readStringFromFile("src/test/resources/filesForTest/exelimport/ResponseBody.json");
        Response response = getDocumentTypes("EXCELCONFIG", SC_OK);
        checkJsonEquality("Проверить, что приходит описание типа документа", expectedResponse, response);
    }

    @Test
    @AllureId("25155")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("exelimport"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить конфигурацию для указанного типа документа")
    @Description("Проверить, что получаем конфигурацию для указанного типа документа")
    void getTheConfigurationForTheSpecifiedDocumentType() {
        String expectedResponse = readStringFromFile(getDocumentValue("EXEL_CONFIG_CONTROLLER"));
        Response response = ExelImportApiSteps.getTheConfigurationForTheSpecifiedDocumentType(SC_OK);
        checkJsonEquality("Проверить, что получаем конфигурацию для указанного типа документа",
                expectedResponse, response);
    }

    @Test
    @AllureId("25158")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageOnly
    @Tags({@Tag("positive"), @Tag("exelimport"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform")})
    @DisplayName("Обновить конфигурацию для указанного типа документа")
    @Description("Проверить, что обновляется конфигурация для указанного типа документа")
    void updateTheConfigurationForTheSpecifiedTypeOfDocument() {
        String expectedResponse = readStringFromFile(getDocumentValue("EXEL_RESPONSE_BODY"));
        Response response = ExelImportApiSteps.updateConfigurationForTheSpecifiedDocumentType
                ("EXCELCONFIG", "MR_PROGRAM", "MR", SC_OK);
        checkJsonEquality("Проверить, что обновляется конфигурация для указанного типа документа",
                expectedResponse, response);
    }

    @Test
    @AllureId("25203")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("exelimport"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить количество документов с заданным типом \"REPORT\"")
    @Description("Проверить, что получаем количество документов с заданным типом \"REPORT\"")
    void getTheNumberOfDocumentsOfAGivenType() {
        String expectedResponse = readStringFromFile(getDocumentValue("EXEL_IMPORT_DOCUMENT_TYPES"));
        Response response = ExelImportApiSteps.getTheNumberOfDocumentsWithTheGivenTypeReport("REPORT", SC_OK);
        checkJsonEquality("Проверить, что получаем количество документов с заданным типом \"REPORT\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("25204")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("exelimport"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REPORT\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"REPORT\" по идентификатору")
    void getDocumentOfTheSpecifiedTypeReportByIdentifier() {
        String expectedResponse = readStringFromFile(getDocumentValue("EXEL_IMPORT_CRUD_FETCH_RESPONSE"));
        Response response = ExelImportApiSteps.getDocumentOfTheSpecifiedTypeReportByIdentifier("REPORT",
                getDocumentValue("EXEL_IMPORT_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"REPORT\" по идентификатору",
                expectedResponse, response);
    }
}
