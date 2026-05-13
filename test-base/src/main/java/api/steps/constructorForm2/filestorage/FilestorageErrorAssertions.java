package api.steps.constructorForm2.filestorage;

import api.model.response.file.ErrorResponse;
import io.qameta.allure.Step;
import org.assertj.core.api.SoftAssertions;

public class FilestorageErrorAssertions {

    @Step("Проверить ошибку storageType")
    public static void assertInvalidStorageType(ErrorResponse response) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getErrors())
                .containsKey("storageType");

        softly.assertThat(response.getErrors().get("storageType"))
                .anyMatch(msg -> msg.contains("not valid"));

        softly.assertAll();
    }

    @Step("Проверить ошибку поля {field}")
    public static void assertValidationError(ErrorResponse response, String field) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getErrors())
                .containsKey(field);

        softly.assertThat(response.getErrors().get(field))
                .isNotEmpty();

        softly.assertAll();
    }

    @Step("Проверить сообщение ошибки поля {field}")
    public static void assertInvalidUuidError(
            ErrorResponse response,
            String field,
            String expectedMessage
    ) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(response.getErrors())
                .containsKey(field);

        softly.assertThat(response.getErrors().get(field))
                .anyMatch(message -> message.contains(expectedMessage));

        softly.assertAll();
    }
}