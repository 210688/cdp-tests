package api.steps.constructorForm2.dictionary;

import api.model.request.dictionary.DictionaryRequest;
import io.restassured.response.Response;
import models.constructorForm.DeleteMetaObjectStateDto;
import models.constructorForm.ErrorResponseDto;
import models.dictionary.DictionaryModel;

import java.util.List;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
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
            Response response = givenAs()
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

            Response response = givenAs()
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
            Response response = givenAs()
                    .delete(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response getDictionaryStructure(DictionaryRequest request, int expectedStatus) {
        int dictionaryId = request.getDictionaryId();

        return step(format("Получить структуру справочника с id %d", request.getDictionaryId()), () -> {
            String url = GET_DICTIONARY_STRUCTURE.getUrlWithParams(dictionaryId);

            Response response = givenAs()
                    .body(request)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatus);
            return response;
        });
    }

    public static void verifyDictionaryNameValidationError(ErrorResponseDto errorDto, String expectedErrorMessage) {
        step(String.format("Проверить, что система возвращает ошибку: '%s'", expectedErrorMessage), () -> {
            String messageText = errorDto
                    .getInnerException()
                    .getInnerException()
                    .getData()
                    .getMessageText();

            assertThat(messageText)
                    .as("Превышение максимальной длины имени справочника")
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyDictionaryDeleted(
            List<DeleteMetaObjectStateDto> deleteResult,
            Integer expectedDictionaryId
    ) {
        step(String.format(
                "Проверить успешное удаление справочника с ID: %s",
                expectedDictionaryId
        ), () -> {

            assertThat(deleteResult)
                    .as("Ответ удаления не должен быть пустым")
                    .hasSize(1);

            DeleteMetaObjectStateDto deletedObject = deleteResult.get(0);

            assertThat(deletedObject.getMetaObject())
                    .as("ID удалённого объекта должен совпадать")
                    .isEqualTo(expectedDictionaryId);

            assertThat(deletedObject.getStatus())
                    .as("Статус удаления должен быть Success")
                    .isEqualTo("Success");

            assertThat(deletedObject.getException())
                    .as("Exception при успешном удалении должен быть null")
                    .isNull();
        });
    }
}



