package api.steps.cdp.mail;

import io.restassured.response.Response;
import models.cdp.mail.MailData;
import models.cdp.mail.MailModel;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.softAssertions;


public class MailSteps {

    /**
     * Запрос на получение информации об Mail
     *
     * @return информация об Mail
     */

    public static MailData getDocumentsForMail(String id, int httpStatusCode) {
        return step("Получить описание документа MAIL по идентификатору ", () -> {
            Response response = givenServiceUser()
                    .get("app/sys/mail/documentTypes/{id}", id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MailData.class);
        });
    }

    public static MailModel obtainingADocumentOfAGivenTypeByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору", () -> {
            Response response = givenServiceUser()
                    .get(MAIL_CRUD_FETCH_ANY_DOCUMENT_TYPE_CODE_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MailModel.class);
        });
    }

    public static void checkMessageFromServer(MailModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static void checkDataInUserProfile(MailData mailData, String expectedAnyDocumentTypeCode, String expectedName,
                                              String expectedTypeClassDocument, String expectedRootNodeClass, String expectedSchemaName) {
        step("Проверить данные типы документа", () -> {
            checkAnyDocumentCode(mailData, expectedAnyDocumentTypeCode);
            checkNameDocument(mailData, expectedName);
            checkTypeClassDocument(mailData, expectedTypeClassDocument);
            checkRootNodeClassDocument(mailData, expectedRootNodeClass);
            checkSchemaName(mailData, expectedSchemaName);
        });
    }

    public static void checkAnyDocumentCode(MailData mailData, String expectedAnyDocumentTypeCode) {
        step("Проверить, что тело ответа содержит ожидаемый код типа документов " + expectedAnyDocumentTypeCode, () -> {
            String actualAnyDocumentTypeCodeValue = mailData.code();
            softAssertions()
                    .assertThat(actualAnyDocumentTypeCodeValue)
                    .overridingErrorMessage("Ожидаемый код - %s, фактический - %s",
                            expectedAnyDocumentTypeCode, actualAnyDocumentTypeCodeValue)
                    .isEqualTo(expectedAnyDocumentTypeCode);
        });
    }

    public static void checkNameDocument(MailData mailData, String expectedName) {
        step("Проверить, что тело ответа содержит ожидаемое имя " + expectedName, () -> {
            String actualCodeValue = mailData.name();
            softAssertions()
                    .assertThat(actualCodeValue)
                    .overridingErrorMessage("Ожидаемый код имени - %s, фактический - %s",
                            expectedName, actualCodeValue)
                    .isEqualTo(expectedName);
        });
    }

    public static void checkTypeClassDocument(MailData mailData, String expectedTypeClassDocument) {
        step("Проверить, что тело ответа содержит ожидаемый тип класса " + expectedTypeClassDocument, () -> {
            String actualTypeClassDocumentValue = mailData.typeClass();
            softAssertions()
                    .assertThat(actualTypeClassDocumentValue)
                    .overridingErrorMessage("Ожидаемый тип класса - %s, фактический - %s",
                            expectedTypeClassDocument, actualTypeClassDocumentValue)
                    .isEqualTo(expectedTypeClassDocument);
        });
    }

    public static void checkRootNodeClassDocument(MailData mailData, String expectedRootNodeClass) {
        step("Проверить, что тело ответа содержит ожидаемый тип класса " + expectedRootNodeClass, () -> {
            String actualRootNodeClassValue = mailData.rootNodeClass();
            softAssertions()
                    .assertThat(actualRootNodeClassValue)
                    .overridingErrorMessage("Ожидаемый тип класса - %s, фактический - %s",
                            expectedRootNodeClass, actualRootNodeClassValue)
                    .isEqualTo(expectedRootNodeClass);
        });
    }

    public static void checkSchemaName(MailData mailData, String expectedSchemaName) {
        step("Проверить, что тело ответа содержит ожидаемый тип схемы " + expectedSchemaName, () -> {
            String actualSchemaNameValue = mailData.schemaName();
            softAssertions()
                    .assertThat(actualSchemaNameValue)
                    .overridingErrorMessage("Ожидаемый тип класса - %s, фактический - %s",
                            expectedSchemaName, actualSchemaNameValue)
                    .isEqualTo(expectedSchemaName);
        });
    }

    public static Response getescriptionOfDocumentTypeMail(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"MAIL\"", () -> {
            Response response = givenServiceUser()
                    .get(MAIL_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeMailByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"MAIL\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MAIL_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(MAIL_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfAllMailDocumentTypes(int httpStatusCode) {
        return step("Получить описание типа документа \"MAIL\" по сервису \"MAIL\"", () -> {
            Response response = givenServiceUser()
                    .get(MAIL_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfTheSpecifiedTypeMailByAnArrayOfIdentifiers(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документ заданного типа \"MAIL\" по массиву идентификаторов", () -> {
            String url = String.format("%s/%s/", MAIL_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("MAIL_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfTheSpecifiedTypeMailByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"MAIL\" по идентификатору", () -> {
            String url = String.format("%s/%s/%s/", MAIL_CRUD_FIND_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeMail(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"MAIL\"", () -> {
            String url = String.format("%s/%s/", MAIL_CRUD_FIND_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeMail(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"MAIL\"", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response pageByPageRetrievalOfDocumentsOfTheSpecifiedMailType(String anyDocumentTypeCode, String pageNum,
                                                                                String pageSize, int httpStatusCode) {
        return step("Постраничное получение документов заданного типа \"MAIL\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", MAIL_CRUD_FIND_ID.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}

