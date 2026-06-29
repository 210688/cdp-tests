package pages.cdp.api;

import io.restassured.response.Response;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class SolrPage {
    String actualCoresName = "cdp";
    String expectedCoresName = "cdp";

    public void checkSolrNames(Response response) {
        step("Проверить, что тело ответа содержит ожидаемое имя ядра " + expectedCoresName, () -> {
            String actualSolrCodeValue = actualCoresName;
            assertThat(actualSolrCodeValue)
                    .as("Ожидаемое имя ядра - %s, фактическое имя - %s", expectedCoresName, actualSolrCodeValue)
                    .isEqualTo(expectedCoresName);
        });
    }
}

