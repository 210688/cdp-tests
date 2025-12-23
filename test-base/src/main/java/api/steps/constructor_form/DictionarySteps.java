package api.steps.constructor_form;

import io.qameta.allure.Param;
import io.restassured.response.Response;
import models.constructorForm.BackendErrorResponse;
import models.constructorForm.ObjectDto;
import models.constructorForm.dictionary.MessageForCreateDictionaryResponse;
import models.dictionary.DictionaryModel;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.DELETE_ROWS_IN_DICTIONARY;
import static data.endpoints.ConstructorFormEndpoint.DICTIONARY_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class DictionarySteps {

    private static final int HTTP_OK = 200;

    private DictionarySteps() {
    }

    public static BackendErrorResponse addElement(int dictionaryId, DictionaryModel body) {
        return addElement(dictionaryId, body, HTTP_OK);
    }

    public static DictionaryModel getElements(int dictionaryId) {
        return getElements(dictionaryId, HTTP_OK);
    }

    public static void deleteAllElements(int dictionaryId) {
        deleteAllElements(dictionaryId, HTTP_OK);
    }

    // ======Универсальные методы======

    public static BackendErrorResponse addElement(int dictionaryId, DictionaryModel body, int expectedStatus) {
        return step(format("Добавить элементы в справочник %d", dictionaryId), () -> {
            String url = DICTIONARY_ENDPOINT.getUrlWithParams(dictionaryId);

            Response response = givenServiceUserCdpV2()
                    .body(body)
                    .post(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedStatus);
            return response.as(BackendErrorResponse.class);
        });
    }

    public static DictionaryModel getElements(int dictionaryId, int expectedStatus) {
        return step(format("Получить элементы справочника %d", dictionaryId), () -> {
            String url = DICTIONARY_ENDPOINT.getUrlWithParams(dictionaryId);

            Response response = givenServiceUserCdpV2()
                    .get(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedStatus);
            return response.as(DictionaryModel.class);
        });
    }

    public static void deleteAllElements(int dictionaryId, int httpStatusCode) {
        String url = DICTIONARY_ENDPOINT.getUrlWithParams(dictionaryId);
        step(format("Удалить все элементы справочника %d", dictionaryId), () -> {
            Response response = givenServiceUserCdpV2()
                    .delete(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static void verifyDictionaryNameValidationError(ObjectDto response, String expectedErrorMessage) {

        step(format("Проверить, что система возвращает ошибку: '%s'", expectedErrorMessage),
                () -> {
            String errorText = response.getInnerException().getInnerException().getData().getMessageText();

                    assertThat(errorText)
                            .as("Ошибка превышения максимальной длины имени справочника")
                            .isEqualTo(expectedErrorMessage);
                });
    }
}
