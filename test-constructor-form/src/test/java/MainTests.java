import data.enums.constructorForm2.FormsEnvironmentConfig;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.constructorForm2.main.MainSteps.checkStructureFormActions;
import static api.steps.constructorForm2.main.MainSteps.getObjectFormAction;
import static data.enums.constructorForm2.FormsEnvironmentConfig.getEnvironmentForm;

@ServiceUser
public class MainTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Owner("Soldatov")
    @AllureId("20708")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить получение данных формы возможностей")
    @Description("Проверить, что форма возможностей возвращает уникальные guide, code и id")
    public void shouldReturnFormActionsWithUniqueFields() {
        FormsEnvironmentConfig forms = getEnvironmentForm();
        Response response = getObjectFormAction("FORM_ACTIONS");
        checkStructureFormActions(response,
                forms.guid,
                forms.code,
                forms.id,
                forms.name);
    }
}
