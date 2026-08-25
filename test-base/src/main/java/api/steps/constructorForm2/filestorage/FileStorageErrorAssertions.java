package api.steps.constructorForm2.filestorage;

import api.model.response.file.ErrorResponse;
import io.qameta.allure.Allure;
import org.assertj.core.api.SoftAssertions;

import java.util.List;
import java.util.Map;

public final class FileStorageErrorAssertions {

    private FileStorageErrorAssertions() {
    }

    public static void assertInvalidStorageType(ErrorResponse response) {
        assertFieldErrorContains(
                response,
                "storageType",
                "not valid"
        );
    }

    public static void assertValidationError(
            ErrorResponse response,
            String field
    ) {
        SoftAssertions softly = new SoftAssertions();
        List<String> fieldErrors = getFieldErrors(response, field, softly);

        Allure.step(
                "Проверить, что поле '" + field + "' содержит сообщение об ошибке",
                () -> softly.assertThat(fieldErrors)
                        .isNotNull()
                        .isNotEmpty()
        );

        softly.assertAll();
    }

    public static void assertFieldErrorContains(
            ErrorResponse response,
            String field,
            String expectedMessage
    ) {
        SoftAssertions softly = new SoftAssertions();
        List<String> fieldErrors = getFieldErrors(response, field, softly);

        Allure.step(
                "Проверить, что сообщение ошибки поля '" + field +
                        "' содержит '" + expectedMessage + "'",
                () -> softly.assertThat(fieldErrors)
                        .isNotNull()
                        .anyMatch(message -> message.contains(expectedMessage))
        );

        softly.assertAll();
    }

    private static List<String> getFieldErrors(
            ErrorResponse response,
            String field,
            SoftAssertions softly
    ) {
        softly.assertThat(response)
                .as("Ответ с ошибкой")
                .isNotNull();

        Map<String, List<String>> errors = response == null ? null : response.getErrors();
        Allure.step(
                "Проверить наличие ошибки для поля '" + field + "'",
                () -> softly.assertThat(errors)
                        .as("Объект errors")
                        .isNotNull()
                        .containsKey(field)
        );

        return errors == null ? null : errors.get(field);
    }
}
