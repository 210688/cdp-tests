package api.steps.constructorForm2.filestorage;

import api.model.response.file.ErrorResponse;
import io.qameta.allure.Allure;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

public final class FilestorageErrorAssertions {

    private FilestorageErrorAssertions() {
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

        List<String> fieldErrors = response.getErrors().get(field);

        Allure.step(
                "Проверить наличие ошибки для поля '" + field + "'",
                () -> softly.assertThat(response.getErrors())
                        .containsKey(field)
        );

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

        List<String> fieldErrors = response.getErrors().get(field);

        Allure.step(
                "Проверить наличие ошибки для поля '" + field + "'",
                () -> softly.assertThat(response.getErrors())
                        .containsKey(field)
        );

        Allure.step(
                "Проверить, что сообщение ошибки поля '" + field +
                        "' содержит '" + expectedMessage + "'",
                () -> softly.assertThat(fieldErrors)
                        .isNotNull()
                        .anyMatch(message -> message.contains(expectedMessage))
        );

        softly.assertAll();
    }
}