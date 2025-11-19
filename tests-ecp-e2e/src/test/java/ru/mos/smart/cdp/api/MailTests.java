package ru.mos.smart.cdp.api;

import api.steps.cdp.mail.MailSteps;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.mail.MailData;
import models.cdp.mail.MailModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.mail.MailSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("MAIL")
public class MailTests {

    @Test
    @AllureId("20353")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить описания документа MAIL в формате JSON")
    @Description("Проверить, что в ответе пришла модель по запрашиваемому типу документа в формате JSON")
    void mailDocumentTypesTests() {
        MailData mailData = getDocumentsForMail("MAIL", SC_OK);
        checkDataInUserProfile(mailData, "MAIL", "Сообщение",
                "ru.reinform.cdp.mail.model.MailDocument", "org.cdp.mail.Mail", "mail");
        assertAll();
    }

    @Test
    @AllureId("21214")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("negative")})
    @DisplayName("Получение документа заданного типа по идентификатору с несуществующими данными")
    @Description("Проверить, что при запросе с несуществующими данными получаем код 400 c ошибкой: " +
            "error on RICodesUtils.briefDocumentTypeCode(systemCode: SYS, anySubsystemCode: SYS_MAIL," +
            " anyDocumentTypeCode: 1)")
    void completeTheRequestCrudFetchAnydocumentTyPecodeIDWithIncorrectData() {
        MailModel errorMessage = obtainingADocumentOfAGivenTypeByIdentifier("1", "1", SC_BAD_REQUEST);
        checkMessageFromServer(errorMessage, "error on RICodesUtils.briefDocumentTypeCode" +
                "(systemCode: SYS, anySubsystemCode: SYS_MAIL, anyDocumentTypeCode: 1)"); //TODO посмотреть код документа
    }

    @Test
    @AllureId("25063")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить описание типа документа \"MAIL\"")
    @Description("Проверить, что получаем описание типа документа \"MAIL\"")
    void getescriptionOfDocumentTypeMail() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_DOCUMENT_TYPES_RESPONSE"));
        Response response = MailSteps.getescriptionOfDocumentTypeMail("MAIL", SC_OK);
        checkJsonEquality("Проверить, что получаем описание типа документа \"MAIL\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("25062")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("negative")})
    @DisplayName("Поиск документов заданного типа \"MAIL\" по узлам JSON")
    @Description("Получить поиск документов заданного типа \"MAIL\" по узлам JSON")
    void searchForDocumentsOfTheSpecifiedTypeMailByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_CRUD_FIND_RESPONSE"));
        Response response = MailSteps.searchForDocumentsOfTheSpecifiedTypeMailByJsonNodes("MAIL", SC_OK);
        checkJsonEquality("Получить поиск документов заданного типа \"MAIL\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("25064")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить описание типа документа \"MAIL\" по сервису \"MAIL\"")
    @Description("Проверить получение описания типа документа \"MAIL\" по сервису \"MAIL\"")
    void getDescriptionOfAllMailDocumentTypes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = MailSteps.getDescriptionOfAllMailDocumentTypes(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"MAIL\" по сервису \"MAIL\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("25059")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить документ заданного типа \"MAIL\" по массиву идентификаторов")
    @Description("Проверить, что получаем документ заданного типа \"MAIL\" по массиву идентификаторов")
    void getDocumentOfTheSpecifiedTypeMailByAnArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_CRUD_FETCH_RESPONSE"));
        Response response = MailSteps.getDocumentOfTheSpecifiedTypeMailByAnArrayOfIdentifiers("MAIL", SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"MAIL\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("25060")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить документ заданного типа \"MAIL\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"MAIL\" по идентификатору")
    void getDocumentOfTheSpecifiedTypeMailByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_CRUD_FIND_ID_RESPONSE"));
        Response response = MailSteps.getDocumentOfTheSpecifiedTypeMailByIdentifier("MAIL",
                getDocumentValue("MAIL_CRUD_FIND_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"MAIL\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("25058")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Получить количество документов заданного типа \"MAIL\"")
    @Description("Проверить, что получаем количество документов заданного типа \"MAIL\"")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeMail() {
        Response response = MailSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeMail("MAIL", SC_OK);
        MailSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeMail(response);
    }

    @Test
    @AllureId("25061")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("mail"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("positive")})
    @DisplayName("Постраничное получение документов заданного типа \"MAIL\"")
    @Description("Проверить, что приходят постранично документы заданного типа \"MAIL\"")
    void pageByPageRetrievalOfDocumentsOfTheSpecifiedMailType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_CRUD_FIND_ID_PAGE_NUM_RESPONSE"));
        Response response = MailSteps.pageByPageRetrievalOfDocumentsOfTheSpecifiedMailType("MAIL", "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что приходят постранично документы заданного типа \"MAIL\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("MAIL_CRUD_FIND_PAGE_NUM_ID"));
    }
}
