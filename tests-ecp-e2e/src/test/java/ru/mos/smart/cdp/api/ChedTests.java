package ru.mos.smart.cdp.api;

import api.steps.cdp.ched.ChedSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.ched.DownloadAsyncRoot;
import models.cdp.erknm.ErknmData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.ched.ChedSteps.*;
import static api.steps.cdp.userProfile.UserProfileSteps.assertDocumentNotFoundMessagePresent;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessageApi.DELETE_DOCUMENT_DOWNLOAD;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("CHED")
public class ChedTests {
    @Test
    @AllureId("21199")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("etp"), @Tag("stage"), @Tag("prod"), @Tag("preprod"), @Tag("cdp"), @Tag("ched")})
    @DisplayName("Получить документ")
    @Description("Проверить, что при вводе id \"1\", в ответе приходит сообщение с ошибкой: 'Получение документа: ресурс не найден, " +
            "Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден.'")
    void completeTheRequestMessageInSynchronousMode() {
        Response response = receivingADocument("1", SC_NOT_FOUND);
        assertDocumentNotFoundMessagePresent(response);
    }

    @Test
    @Comment(description = "На проде нет в бд документа с type UPLOAD")
    @AllureId("24683")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Загрузить документ с типом \"UPLOAD\"")
    @Description("Проверить, что приходит загружаемый документ с типом \"UPLOAD\"")
    void uploadDocument() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_ASYNC_ID_UPLOAD_RESPONSE"));
        Response response = ChedSteps.uploadDocument(getDocumentValue("CHED_ASYNC_ID_UPLOAD"), SC_OK);
        checkJsonEquality("Проверить, что приходит загружаемый документ с типом \"UPLOAD\"", expectedResponse,
                response);
    }

    @Test
    @AllureId("24682")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ched")})
    @DisplayName("Получить документ с типом \"DOWNLOAD\"")
    @Description("Проверить, что получаем документ с типом \"DOWNLOAD\"")
    void getADocumentWithTheTypeDownload() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_ASYNC_ID_DOWNLOAD_RESPONSE"));
        Response response = ChedSteps.getADocumentWithTheTypeDownload(getDocumentValue("CHED_ASYNC_ID_DOWNLOAD"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ с типом \"DOWNLOAD\"", expectedResponse,
                response);
    }

    @Test
    @AllureId("23902")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ched")})
    @DisplayName("Получить статус \"SUCCESS\" загрузки файла с типом \"DOWNLOAD\"")
    @Description("Проверить, что получаем статус \"SUCCESS\" загрузки файла с типом \"DOWNLOAD\"")
    void requestForDownloadStatusesWithTypeDownload() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_ASYNC_STATUS_ID_DOWNLOAD_RESPONSE"));
        Response response = ChedSteps.requestForDownloadStatusesWithTypeDownload(getDocumentValue("CHED_ASYNC_STATUS_ID_DOWNLOAD"), SC_OK);
        checkJsonEquality("Проверить, что получаем статус \"SUCCESS\" загрузки файла с типом \"DOWNLOAD\"",
                expectedResponse, response);
    }

    @Test
    @Comment(description = "На проде нет в бд документа с type UPLOAD")
    @AllureId("24684")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Запрос статусов загрузки с типом \"UPLOAD\"")
    @Description("Проверить, что получаем документ с типом запрос статусов загрузки с типом \"UPLOAD\"")
    void requestForDownloadStatusesWithTypeUpload() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_ASYNC_STATUS_ID_UPLOAD_RESPONSE"));
        Response response = ChedSteps.requestForDownloadStatusesWithTypeUpload(getDocumentValue("CHED_ASYNC_STATUS_ID_UPLOAD"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ с типом запрос статусов загрузки с типом \"UPLOAD\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24757")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"),
            @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа \"DOWNLOAD\" виртуальной сущности" +
            " (включая состояние документа до и после внесения изменений)")
    @Description("Проверить, что получаем полную информацию записи лога документа \"DOWNLOAD\" виртуальной сущности" +
            " (включая состояние документа до и после внесения изменений)")
    void getFullInformationAboutTheLogEntryOfTheDowloadDocumentOfAVirtualEntity() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_LOG_ROW_LOGID_ID_RESPONSE"));
        Response response = ChedSteps.getFullInformationAboutTheLogEntryOfTheDowloadDocumentOfAVirtualEntity(getDocumentValue
                ("CHED_LOG_ROW_LOGID_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа \"DOWNLOAD\"" +
                " виртуальной сущности(включая состояние документа до и после внесения изменений)", expectedResponse, response);
    }

    @Test
    @AllureId("24753")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"),
            @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH")
    @Description("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH")
    void updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatch() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_RESPONSE"));
        Response response = ChedSteps.updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatch("DOWNLOAD",
                getDocumentValue("CHED_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_RESPONSE_RENAME"));
        Response responses = ChedSteps.updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatchRename("DOWNLOAD",
                getDocumentValue("CHED_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH" +
                        "c изменёнными параметрами value, status",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24752")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"),
            @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PUT")
    @Description("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PUT")
    void updateDocumentDataOfTheSpecifiedTypeDownloadPartialPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_RESPONSE"));
        Response response = ChedSteps.updateDocumentDataOfTheSpecifiedTypeDownloadPartialPut("DOWNLOAD",
                getDocumentValue("CHED_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_RESPONSE_RENAME"));
        Response responses = ChedSteps.updateDocumentDataOfTheSpecifiedTypeDownloadPartialPutRename("DOWNLOAD",
                getDocumentValue("CHED_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH" +
                        "c изменнёнными параметрами value, status",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24755")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"),
            @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"DOWNLOAD\" (полное)")
    @Description("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (полное)")
    void updateDocumentDataOfTheSpecifiedTypeDownloadFull() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CHED_CRUD_UPDATE_RESPONSE"));
        Response response = ChedSteps.updateDocumentDataOfTheSpecifiedTypeDownloadFull("DOWNLOAD",
                getDocumentValue("CHED_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (полное)",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("CHED_CRUD_UPDATE_RESPONSE_RENAME"));
        Response responses = updateDocumentDataOfTheSpecifiedTypeDownloadFullRename("DOWNLOAD",
                getDocumentValue("CHED_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляем данные документа заданного типа \"DOWNLOAD\" (полное)" +
                        "c изменнёными параметрами status, fileAlfId, fileChedId, system, dateRequest, fileId, asgufCode," +
                        "externalId, chedDocumentClass, folderId",
                expectedResponses, responses);
    }

    @Test
    @Comment(description = "Нельзя создавать документы на проде по ched")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24751")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ched"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать документ заданного типа \"DOWNLOAD\"")
    @Description("Проверить, что создаётся документ заданного типа \"DOWNLOAD\"")
    void createDocumentOfTheSpecifiedTypeDownload() {
        DownloadAsyncRoot actualDocumentSend = ChedSteps.createDocumentOfTheSpecifiedTypeDownload("DOWNLOAD", SC_OK);
        ChedSteps.checkThatDocumentOfTheSpecifiedTypeDownloadIsBeingCreated(actualDocumentSend,
                getDocumentValue("SUBSCRIPTION_TYPE_EXTERNAL"), "11536",
                getDocumentValue("SUBSCRIPTION_TYPE_EXTERNAL_ID_SEND"));
        String eventId = actualDocumentSend.getId();
        DownloadAsyncRoot documentDelete = deleteDocumentOfSpecifiedTypeDownload(eventId, "DOWNLOAD", SC_OK);
        ChedSteps.checkThatDocumentOfTheSpecifiedTypeDownloadIsBeingDelete(documentDelete,
                getDocumentValue("SUBSCRIPTION_TYPE_EXTERNAL"), "11536",
                getDocumentValue("SUBSCRIPTION_TYPE_EXTERNAL_ID_SEND"));
        ErknmData errorMessage = deleteSecondTimeDocumentOfSpecifiedTypeDownload(eventId, "DOWNLOAD", SC_NOT_FOUND);
        ChedSteps.verifyThatTheDocumentIsDeletedForTheGivenTypeDownload(errorMessage, DELETE_DOCUMENT_DOWNLOAD.content);
    }
}


