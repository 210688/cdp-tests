package ru.mos.smart.cdp.api;

import api.steps.cdp.etp.EtpSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.etp.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static api.steps.cdp.etp.EtpSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.*;
import static utils.ErrorMessage.ERKNM_ERROR;
import static utils.ErrorMessageApi.DELETE_DOCUMENT_STATUS_FOR_PGU;
import static utils.FileUtils.readStringFromFile;
import static utils.RandomUtils.randomUUIDGenerator;

@Epic("OASI")
@Feature("CDP")
@Story("ETP")
public class EtpTests {

    @Test
    @AllureId("21201")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Прием статуса ПГУ по версии 6.1 c идентификатор сообщения ПСО \"PGU-STATUS-V61\" и c телом документа \"d\"")
    @Description("Проверить, что в ответе на запрос c идентификатором сообщения ПСО \"PGU-STATUS-V61\" и c телом документа \"d\" получаем ошибку: " +
            " \"Ошибка обработки XML объекта.javax.xml.bind.UnmarshalException\" ")
    void completeTheRequestMessageInSynchronousMode() {
        EtpData errorMessage = acceptanceOfPSUStatusAccordingToVersion("PGU-STATUS-V61", SC_INTERNAL_SERVER_ERROR);
        checkErrorMessagePgu(errorMessage, ERKNM_ERROR.content);
    }
    @Test
    @Comment(description = "Отправка статуса ПГУ отправка post запроса, запрещено на продуктивной среде")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("20951")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"), @Tag("platform"),
            @Tag("positive")})
    @DisplayName("Выполнить подключения компонента ЕЦП etp к ЕТПМВ")
    @Description("Проверить, что ETP читает сообщение из очереди и записывает его в лог msglog")
    void checkConnectEtpForEtpmv() {
        String randomUuid = randomUUIDGenerator();
        uploadStatusForPgu6_1("1234567890", randomUuid, SC_OK);
        //String fileId = itemData.getId();
        STATUSFORPGU documentAttributes = new STATUSFORPGU(randomUuid);
        StatusWrapper requestWrapper = new StatusWrapper(documentAttributes);
        ResponseStatusForPguItem[] documentInfo = findEventsMessageType(requestWrapper, "STATUS_FOR_PGU", SC_OK);
    }

    @Test
    @AllureId("24243")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Обновить данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared1\"")
    @Description("Проверить, что обновляются данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared1\"")
    void updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithXml() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_PATCH_ID_RESPONSE"));
        Response response = EtpSteps.updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithXml
                ("STATUS-FOR-PGU-STATE", getDocumentValue("ETP_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared1\"", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ETP_CRUD_PATCH_ID_RESPONSE_XML"));
        Response responses = updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithWithModifiedXml
                ("STATUS-FOR-PGU-STATE", getDocumentValue("ETP_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared!\"", expectedResponses, responses);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2284")
    @AllureId("24244")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive"),
    @Tag("defect")})
    @DisplayName("Частично обновить документ типа \"STATUS-FOR-PGU-V61\" методом Patch")
    @Description("Проверить, что частично обновляется документ типа \"STATUS-FOR-PGU-V61\" методом Patch с" +
            " изменённым значением ResponseDate \"2024-03-27T03:23:21.213\"")
    void updateDocumentDataOfAGivenTypeViaJsonPatchPatch() throws IOException {
        performPatchUpdate("2020-03-27T03:24:21.213", "ETP_CRUD_PATCH_ID_CONTROLLER_RESPONSE");
        performPatchUpdate("2024-03-27T03:23:21.213", "ETP_CRUD_PATCH_ID_CONTROLLER_RESPONSE_DATA");
    }
    private void performPatchUpdate(String responseDate, String expectedResponseKey) throws IOException {
        List<EtpCrudItem> etpCrudItems = createEtpCrudItems(responseDate);
        String expectedResponse = readStringFromFile(getDocumentValue(expectedResponseKey));
        Response response = EtpSteps.updateDocumentDataOfAGivenTypeViaJsonPatchPatch(
                etpCrudItems, "STATUS-FOR-PGU-V61",
                getDocumentValue("ETP_CRUD_PATCH_ID_CONTROLLER"), SC_OK);
        checkJsonEquality("Проверить, что частично обновляется документ типа \"STATUS-FOR-PGU-V61\" методом" +
                " Patch с изменённым значением ResponseDate \"2024-03-27T03:23:21.213\" \"" + responseDate + "\"", expectedResponse, response);
    }

    private List<EtpCrudItem> createEtpCrudItems(String responseDate) {
        List<EtpCrudItem> etpCrudItems = new ArrayList<>();
        EtpCrudItem etpCrudItem = new EtpCrudItem()
                .setOp("replace")
                .setPath("/statusForPguV6_1Doc/StatusForPGUV6_1/CoordinateStatusMessage/CoordinateStatusDataMessage/ResponseDate")
                .setValue(responseDate);
        etpCrudItems.add(etpCrudItem);
        return etpCrudItems;
    }

    @Test
    @AllureId("24245")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Обновить документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное)")
    @Description("Проверить, что обновляется документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное)")
    void updateDocumentOfSpecifiedTypeStatusForPguStateFull() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_UPDATE_ID_RESPONSE"));
        Response response = EtpSteps.updateDocumentOfSpecifiedTypeStatusForPguStateFull("STATUS-FOR-PGU-STATE",
                getDocumentValue("ETP_CRUD_UPDATE_ID"), SC_OK);
        checkJsonBlockEqualityExcludingFields("Проверить, что обновляется документ заданного типа" +
                        " \"STATUS-FOR-PGU-STATE\" (полное)",
                expectedResponse,
                response,
                "xml");
        String expectedResponses = readStringFromFile(getDocumentValue("ETP_CRUD_UPDATE_ID_RESPONSE_CHANGE"));
        Response responses = updateDocumentOfGivenTypeStatusForPguStateFullWithChangedParameterCurrentAttemptNumber
                ("STATUS-FOR-PGU-STATE", getDocumentValue("ETP_CRUD_UPDATE_ID"), SC_OK);
        checkJsonBlockEqualityExcludingFields("Проверить, что обновляется документ заданного типа" +
                        " \"STATUS-FOR-PGU-STATE\" (полное) с изменными параметрами currentAttemptNumber, documentType," +
                        " documentId, maxAttempts, delay, multiplier, currentAttemptNumber, shouldMakeAttempt",
                expectedResponses,
                responses,
                "xml");
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2329")
    @AllureId("24261")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive"),
            @Tag("defect")})
    @DisplayName("Поиск документов заданного типа \"STATUS-FOR-PGU-V61\"")
    @Description("Проверить, что получаем документ заданного типа \"STATUS-FOR-PGU-V61\"")
    void searchForDocumentsOfTheGivenTypeStatusForPguV61ByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_FIND_RESPONSE"));
        Response response = EtpSteps.searchForDocumentsOfTheGivenTypeStatusForPguV61ByJsonNodes("STATUS-FOR-PGU-V61", SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"STATUS-FOR-PGU-V61\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24113")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить описание типа документа \"PGU-STATUS-V60\" по сервису \"ETP\"")
    @Description("Проверить получение описания типа документа \"PGU-STATUS-V60\" по сервису \"ETP\"")
    void getDescriptionOfDocumentTypePguStatusV60() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_DOCUMENT_TYPES_PGU-STATUS-V60_RESPONSE"));
        Response response = EtpSteps.getDescriptionOfDocumentTypePguStatusV60(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"PGU-STATUS-V60\" по сервису \"ETP\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24109")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить записи лога документа/виртуальной сущности типа \"STATUS-FOR-PGU-V61\"")
    @Description("Проверить получаем записи лога документа/виртуальной сущности типа \"STATUS-FOR-PGU-V61\"")
    void getLogRecordsOfDocumentVirtualEntityOfCertainType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_LOG_DOC_ID_RESPONSE"));
        Response response = EtpSteps.getLogRecordsOfDocumentVirtualEntityOfCertainType("STATUS-FOR-PGU-V61",
                getDocumentValue("ETP_LOG_DOC_ID"), "ASC", SC_OK);
        checkJsonEquality("Проверить получаем записи лога документа/виртуальной сущности типа \"STATUS-FOR-PGU-V61\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24246")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в etp")
    @Description("Проверить получаем записи лога и виртуальных сущностей с тем же идентификатором")
    void getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdEtp() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_LOG_DOC_ID_RESPONSE"));
        Response response = EtpSteps.getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdEtp(getDocumentValue("ETP_LOG_DOC_ID"),
                "ASC", SC_OK);
        checkJsonEquality("Проверить получаем записи лога и виртуальных сущностей с тем же идентификатором",
                expectedResponse, response);
    }

    @Test
    @AllureId("24250")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить документы заданного типа \"STATUS-FOR-PGU-STATE\" по массиву идентификаторов")
    @Description("Проверить получаем документы заданного типа \"STATUS-FOR-PGU-STATE\" по массиву идентификаторов")
    void getDocumentsOfTheSpecifiedTypeByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_FETCH_RESPONSE"));
        Response response = EtpSteps.getDocumentsOfTheSpecifiedTypeByArrayOfIdentifiers("STATUS-FOR-PGU-STATE", SC_OK);
        checkJsonEquality("Проверить получаем документы заданного типа \"STATUS-FOR-PGU-STATE\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24252")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить документы заданного \"STATUS-FOR-PGU-STATE\" типа по идентификатору")
    @Description("Проверить, что получаем документы заданного \"STATUS-FOR-PGU-STATE\" типа по идентификатору")
    void getDocumentsOfTheSpecifiedTypeByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_FETCH_ID_RESPONSE"));
        Response response = EtpSteps.getDocumentsOfTheSpecifiedTypeByIdentifier("STATUS-FOR-PGU-STATE",
                getDocumentValue("ETP_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить получаем документы заданного \"STATUS-FOR-PGU-STATE\" типа по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24248")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить полную информацию записи лога документа в ETP")
    @Description("Проверить, что получаем полную информацию записи лога документа в ETP")
    void getFullLogEntryInformationForDocumentVirtualEntity() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_LOG_ROW_ID_RESPONSE"));
        Response response = EtpSteps.getFullLogEntryInformationForDocumentVirtualEntity(getDocumentValue("ETP_LOG_ROW_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в ETP",
                expectedResponse, response);
    }

    @Test
    @AllureId("24253")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить постраничное документы заданного типа \"STATUS-FOR-PGU-STATE\"")
    @Description("Проверить, что получаем постраничное документы заданного типа \"STATUS-FOR-PGU-STATE\"")
    void getPageByPageDocumentsOfTheSpecifiedType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ETP_CRUD_FETCH_PAGESIZE_RESPONSE"));
        Response response = EtpSteps.getPageByPageDocumentsOfTheSpecifiedType("STATUS-FOR-PGU-STATE", "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем постраничное документы заданного типа \"STATUS-FOR-PGU-STATE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ETP_CRUD_FETCH_PAGESIZE_ID"));

    }

    @Test
    @AllureId("24111")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить количество документов заданного типа \"STATUS-FOR-PGU-V61\"")
    @Description("Проверить, что получаем количество документов заданного типа \"STATUS-FOR-PGU-V61\"")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeStatusForPguV61() {
        Response response = EtpSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeStatusForPguV61("STATUS-FOR-PGU-V61", SC_OK);
        EtpSteps.checkTheNumberOfDocumentsOfTheSpecifiedType(response);
    }

    @Test
    @Comment(description = "Нельзя создвать документы на проде для etp")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24079")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("etp"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"), @Tag("positive"),})
    @Tag("onPreprodAndStageOnly")
    @DisplayName("Создать документ заданного типа \"STATUS-FOR-PGU-V61\"")
    @Description("Проверить, что создаётся документ заданного типа \"STATUS-FOR-PGU-V61\"")
    void createDocumentOfTheSpecifiedTypeStatusForPguV61() {
        EtpStatusForPguRoot actualDocumentSend = EtpSteps.createDocumentOfTheSpecifiedTypeStatusForPguV61
                ("STATUS-FOR-PGU-V61", SC_OK);
        EtpSteps.verifyThatDocumentOfTheSpecifiedTypeStatusForPguV61IsBeingCreated(actualDocumentSend,
                "VERSION_6_1", getDocumentValue("ETP_CRUD_SERVICE"), getDocumentValue("ETP_CRUD_STATUS_CODE"));
        String eventId = actualDocumentSend.getId();
        EtpStatusForPguRoot documentDelete = EtpSteps.deleteDocumentOfTheSpecifiedTypeStatusForPguV61(eventId, "STATUS-FOR-PGU-V61", SC_OK);
        EtpSteps.verifyThatDocumentOfTheSpecifiedTypeStatusForPguV61IsBeingDelete(documentDelete,
                "VERSION_6_1", getDocumentValue("ETP_CRUD_SERVICE"), getDocumentValue("ETP_CRUD_STATUS_CODE"));
        ErknmData errorMessage = EtpSteps.deleteAgainDocumentOfTheSpecifiedTypeStatusForPguV61(eventId, "STATUS-FOR-PGU-V61", SC_NOT_FOUND);
        EtpSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeStatusForPguV61(errorMessage, DELETE_DOCUMENT_STATUS_FOR_PGU.content);
    }
}




