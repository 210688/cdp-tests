package api.steps.dictionary;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import ru.mos.smart.models.dicts.DictionarElement.DictionaryData;
import ru.mos.smart.models.dicts.DictionaryAttributes;
import ru.mos.smart.models.dicts.DictionaryDataResponse;

import java.io.File;
import java.util.Map;

import static helper.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.BATCH_IMPORT_DICTIONARY;
import static ru.mos.smart.data.endpoints.MdmEndpoint.*;
import static ru.mos.smart.utils.SoftAssertUtils.softAssertions;

public class DictionarySteps {

    private static RequestSpecification multipartRequestSpecification() {
        return getAuthorizationToken()
                .contentType(MULTIPART);
    }

    public static void saveDictionary(DictionaryData registrationAttributes, int httpStatusCode) {
        step("Сохранить изменения в справочнике", () -> {
            Response response = getAuthorizationToken()
                    .body(registrationAttributes)
                    .log().all()
                    .post("mdm/api/v1/nsi/dict/save")
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static DictionaryAttributes[] getDictionaryData(String dictionaryInfoData, int httpStatusCode) {
        return step("Получить информацию о справочнике", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_GET_ELEMENT_DICT.getPath() + dictionaryInfoData)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DictionaryAttributes[].class);
        });
    }

    public static Response importBatchDictionary(File file, int expectedStatusCode) {
        return step("Импортировать системный справочник в систему", () -> {
            RequestSpecification requestSpec = multipartRequestSpecification();
            Response response = requestSpec
                    .multiPart("zipFile", file)
                    .post(BATCH_IMPORT_DICTIONARY)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response;
        });
    }

    public static void deleteStatusByDict(DictionaryDataResponse dataResponse, int httpStatusCode) {
        step("Установить статус удален справочнику", () -> {
            Response response = getAuthorizationToken()
                    .body(dataResponse)
                    .post(MDM_SAVE_OR_EDIT_DICT.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

/*    public static Response getDictAsCode(DictionaryDataResponse appendedPdfPageResponse, int httpStatusCode) {
        return step("Получить информацию о справочнике по коду", () -> {
            String endpoint = APPEND_PDF_PAGES_PREVIEW.path;
            Response = getAuthorizationToken()
                    .body(appendedPdfPageResponse)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }*/

    public static Response getDictAsCode(String dictCode, int httpStatusCode) {
        return step("Получить справочник по коду", () -> {
            String endpoint = MDM_INFO_AS_DICT.getPath().replace("{dict_code}", dictCode);
            Response response = getAuthorizationToken()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkCreatedElement(DictionaryAttributes[] createdElements, String expectedCode, String expectedName,
                                           String expectedSystem, String expectedGroup) {
        step("Проверить, что созданный элемент соответствует ожидаемым значениям", () -> {

            softAssertions()
                    .assertThat(createdElements)
                    .as("Проверить, что элементы были получены")
                    .isNotEmpty();

            DictionaryAttributes actualElement = createdElements[0];
            softAssertions()
                    .assertThat(actualElement.code())
                    .as("Проверить что поле 'code' заполнено")
                    .withFailMessage("Ожидаемый статус поле 'code' - %s, фактический - %s", expectedCode, actualElement.code())
                    .isEqualTo(expectedCode);

            softAssertions()
                    .assertThat(actualElement.name())
                    .as("Проверить что поле 'name' заполнено")
                    .withFailMessage("Ожидаемый статус поле 'name' - %s, фактический - %s", expectedName, actualElement.name())
                    .isEqualTo(expectedName);

            softAssertions()
                    .assertThat(actualElement.system())
                    .as("Проверить что поле 'system' заполнено")
                    .withFailMessage("Ожидаемый статус поле 'system' - %s, фактический - %s", expectedSystem, actualElement.system())
                    .isEqualTo(expectedSystem);

            softAssertions()
                    .assertThat(actualElement.group())
                    .as("Проверить что поле 'group' заполнено")
                    .withFailMessage("Ожидаемый статус поле 'group' - %s, фактический - %s", expectedGroup, actualElement.group())
                    .isEqualTo(expectedGroup);

            softAssertions()
                    .assertThat(actualElement.id())
                    .as("Проверить что поле 'id' заполнено")
                    .withFailMessage("Ожидаемый статус поле 'id' не должен быть пустым.")
                    .isNotEmpty();
        });
    }

    public static void checkItemsArrayIsEmpty(DictionaryAttributes[] dictionaryItems) {
        step("Проверить, что список элементов пуст после удаления", () -> {
            assertThat(dictionaryItems)
                    .as("Проверить, что список элементов пуст")
                    .isEmpty();
        });
    }

    public static void checkAttributeRequiredError(DictionaryAttributes[] dictionaryItems, String group) {
        step("Проверить наличие ошибки обязательного поля", () -> {
            assertThat(dictionaryItems)
                    .as("Элементы не должны быть сохранены при ошибке")
                    .isEmpty();
        });
    }

    public static void checkDictionaryItem(DictionaryAttributes[] dictionaryAttributes, Integer expectedAttributeDeleted, String expectedCodeDictionary,
                                           String expectedDataDictionary, String expectedIdDictionary, Integer expectedIntDictionary) {
        step("Проверить данные справочника \"Для проверки структуры JSON\" ", () -> {
            checkDictionaryDeletedStatus(dictionaryAttributes, expectedAttributeDeleted);
            checkDictionaryCode(dictionaryAttributes, expectedCodeDictionary);
            checkDictionaryData(dictionaryAttributes, expectedDataDictionary);
            checkDictionaryId(dictionaryAttributes, expectedIdDictionary);
            checkDictionaryInt(dictionaryAttributes, expectedIntDictionary);
        });
    }

    public static void checkDictionaryDeletedStatus(DictionaryAttributes[] dictionaryAttributes, Integer expectedAttributeDeleted) {
        step("Проверить, что статус справочника 'deleted' имеет значение '0' " + expectedAttributeDeleted, () -> {
            Integer actualDeletedStatus = dictionaryAttributes[0].deleted();
            softAssertions()
                    .assertThat(actualDeletedStatus)
                    .as("Проверить статус 'deleted' ")
                    .withFailMessage("Ожидаемый статус 'deleted' справочника - %s, фактический статус - %s",
                            expectedAttributeDeleted, actualDeletedStatus)
                    .isEqualTo(expectedAttributeDeleted);
        });
    }

    public static void checkDictionaryCode(DictionaryAttributes[] dictionaryAttributes, String expectedCodeDictionary) {
        step("Проверить, что тело ответа содержит ожидаемый код справочника " + expectedCodeDictionary, () -> {
            String actualCodeDictionary = dictionaryAttributes[0].code();
            softAssertions()
                    .assertThat(actualCodeDictionary)
                    .as("Проверить код справочника")
                    .withFailMessage("Ожидаемый код справочника - %s, фактический - %s", expectedCodeDictionary, actualCodeDictionary)
                    .isEqualTo(expectedCodeDictionary);
        });
    }

    public static void checkDictionaryData(DictionaryAttributes[] actualDictionaryData, String expectedDataDictionary) {
        step("Проверить, что тело ответа содержит ожидаемое поле данных справочника " + expectedDataDictionary, () -> {
            String actualDataDictionary = actualDictionaryData[0].data();
            softAssertions()
                    .assertThat(actualDataDictionary)
                    .as("Проверить поле данных справочника")
                    .withFailMessage("Ожидаемое поле данных справочника- %s, фактическое - %s",
                            expectedDataDictionary, actualDataDictionary)
                    .isEqualTo(expectedDataDictionary);
        });
    }

    public static void checkDictionaryId(DictionaryAttributes[] actualDictionaryData, String expectedIdDictionary) {
        step("Проверить, что тело ответа содержит ожидаемый id справочника " + expectedIdDictionary, () -> {
            String actualIdDictionary = actualDictionaryData[0].id();
            softAssertions()
                    .assertThat(actualIdDictionary)
                    .as("Проверить 'id' справочника")
                    .withFailMessage("Ожидаемый ID справочника - %s, фактический - %s", expectedIdDictionary, actualIdDictionary)
                    .isEqualTo(expectedIdDictionary);
        });

    }

    public static void checkDictionaryInt(DictionaryAttributes[] actualDictionaryData, Integer expectedIntDictionary) {
        step("Проверить, что тело ответа содержит ожидаемый int справочника " + expectedIntDictionary, () -> {
            Integer actualIntDictionary = actualDictionaryData[0].jsonMemberInt();
            softAssertions()
                    .assertThat(actualIntDictionary)
                    .as("Проверить 'int' справочника")
                    .withFailMessage("Ожидаемый INT справочника - %s, фактический - %s", expectedIntDictionary, actualIntDictionary)
                    .isEqualTo(expectedIntDictionary);
        });
    }

    public static void checkStatusDict(Response response, int expectedDeletedValue) {
        step("Проверить значение поля 'deleted'", () -> {
            int actualDeletedValue = response.jsonPath().getInt("dict.deleted");
            assertThat(actualDeletedValue)
                    .as("Ожидаемое значение поля 'deleted' - '%s', фактическое - '%s'", expectedDeletedValue, actualDeletedValue)
                    .isEqualTo(expectedDeletedValue);
        });
    }

    public static void checkKeyValue(Response response, String key, Boolean expectedValue) {
        step("Проверяем значение ключа '" + key + "'", () -> {
            Map<String, Object> responseMap = response.jsonPath().getMap("$");
            assertThat(responseMap).containsKey(key);
            Object value = responseMap.get(key);
            assertThat(value).isNotNull().isInstanceOf(Boolean.class).isEqualTo(expectedValue);
        });
    }


}
