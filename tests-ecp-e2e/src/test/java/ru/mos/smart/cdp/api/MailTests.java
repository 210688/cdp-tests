package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.mail.MailSteps;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.mail.MailData;
import ru.mos.smart.models.mail.MailModel;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.api.steps.cdp.mail.MailSteps.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonEquality;
import static ru.mos.smart.utils.SoftAssertUtils.assertAll;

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
    void getescriptionOfDocumentTypeMail() {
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
    void searchForDocumentsOfTheSpecifiedTypeMailByJsonNodes() {
        String expectedResponse = readStringFromFile(getDocumentValue("MAIL_CRUD_FIND_RESPONSE"));
        Response response = MailSteps.searchForDocumentsOfTheSpecifiedTypeMailByJsonNodes("MAIL", SC_OK);
        checkJsonEquality("Получить поиск документов заданного типа \"MAIL\" по узлам JSON",
                expectedResponse, response);
    }
}
