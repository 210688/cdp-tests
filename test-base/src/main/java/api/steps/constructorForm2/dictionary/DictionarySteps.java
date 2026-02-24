package api.steps.constructorForm2.dictionary;

import api.model.request.dictionary.DictionaryRequest;
import io.restassured.response.Response;
import models.constructorForm.ErrorResponseDto;
import models.dictionary.DictionaryModel;

import java.util.Optional;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.DICTIONARY_ENDPOINT;
import static data.endpoints.ConstructorFormEndpoint.GET_DICTIONARY_STRUCTURE;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class DictionarySteps {

    private static final int HTTP_OK = 200;

    private DictionarySteps() {
    }

    public static void addElement(int dictionaryId, DictionaryModel body) {
        addElement(dictionaryId, body, HTTP_OK);
    }

    public static DictionaryModel getElements(int dictionaryId) {
        return getElements(dictionaryId, HTTP_OK);
    }

    public static void deleteAllElements(int dictionaryId) {
        deleteAllElements(dictionaryId, HTTP_OK);
    }

    // ======Универсальные методы======

    public static void addElement(int dictionaryId, DictionaryModel body, int expectedStatus) {
        step(format("Добавить элементы в справочник %d", dictionaryId), () -> {
            String url = DICTIONARY_ENDPOINT.getUrlWithParams(dictionaryId);

            Response response = givenServiceUserCdpV2()
                    .body(body)
                    .post(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedStatus);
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

    public static void verifyDictionaryNameValidationError(ErrorResponseDto response, String expectedErrorMessage) {

        step(String.format("Проверить, что система возвращает ошибку: '%s'", expectedErrorMessage), () -> {

            // Попытка получить MessageText безопасно через Optional
            String errorText = Optional.ofNullable(response.getInnerException())
                    // Если есть вложенный InnerException, берем его, иначе используем текущий
                    .map(inner -> inner.getInnerException() != null ? inner.getInnerException() : inner)
                    .map(ErrorResponseDto.InnerException::getData)
                    .map(ErrorResponseDto.Data::getMessageText)
                    .orElseThrow(() -> new RuntimeException("MessageText отсутствует в ответе ErrorResponseDto"));

            // Проверка текста ошибки
            assertThat(errorText)
                    .as("Ошибка превышения максимальной длины имени справочника")
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getDictionaryStructure(DictionaryRequest request, int expectedStatus) {
        int dictionaryId = request.getDictionaryId();

        return step(format("Получить структуру справочника с id %d", request.getDictionaryId()), () -> {
            String url = GET_DICTIONARY_STRUCTURE.getUrlWithParams(dictionaryId);

            Response response = getConstructorForm2ServiceUser()
                    .body(request)
                    .post(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatus);
            return response;
        });
    }
}
