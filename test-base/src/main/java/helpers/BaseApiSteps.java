package helpers;

import io.qameta.allure.Step;

import static java.lang.String.format;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class BaseApiSteps {

    @Step("Ожидаемый код ответа = {expectedCode}")
    public static void checkStatusCode(int actualCode, int expectedCode) {
        assertThat(actualCode)
                .overridingErrorMessage(
                        format("Актуальный код ответа (%s) не совпадает с ожидаемым (%s)",
                                actualCode, expectedCode)
                )
                .isEqualTo(expectedCode);
    }
}
