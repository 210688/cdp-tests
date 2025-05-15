package pages.cdp;

import io.qameta.allure.Param;
import models.cdp.cdpMain.FormData;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.Assertions.assertThat;

public class FormPage {


    public void checkOpportunitiesGuid(
            @Param(mode = HIDDEN) FormData actualOpportunitiesGuid,
            @Param(mode = HIDDEN) String expectedOpportunitiesGuid) {
        step("Проверить, что тело ответа содержит ожидаемый guid " + expectedOpportunitiesGuid, () -> {
            String actualOpportunitiesGuidValue = actualOpportunitiesGuid.guid();
            assertThat(actualOpportunitiesGuidValue)
                    .overridingErrorMessage("Ожидаемый guid формы возможностей - %s, фактический - %s",
                            expectedOpportunitiesGuid, actualOpportunitiesGuidValue)
                    .isEqualTo(expectedOpportunitiesGuid);
        });
    }

    public void checkRegistryGuid(
            @Param(mode = HIDDEN) FormData actualRegistryGuid,
            @Param(mode = HIDDEN) String expectedRegistryGuid) {
        step("Проверить, что тело ответа содержит ожидаемый источник данных " + expectedRegistryGuid, () -> {
            String actualSourceValue = actualRegistryGuid.guid();
            assertThat(actualSourceValue)
                    .overridingErrorMessage("Ожидаемый  источник данных - %s, фактический - %s", expectedRegistryGuid, actualSourceValue)
                    .isEqualTo(expectedRegistryGuid);
        });
    }
}
