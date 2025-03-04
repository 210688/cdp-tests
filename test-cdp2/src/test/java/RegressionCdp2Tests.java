import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static authorization.AuthorizationSpec.getAuthorizationBearTokenForCdp;
import static helper.BaseApiSteps.checkStatusCode;
import static steps.CdpSteps.listUserInOrganization;

public class RegressionCdp2Tests {

    @Test
    void getSource() {
        Response response = getAuthorizationBearTokenForCdp()
                .get("camunda7-integration/api/CamundaDataSources/GetSources")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    @DisplayName("Роли пользователя")
    @Description("Проверить, что создается форма справочника в папке")
    void checkUserInOrganizationEo() {
        listUserInOrganization(200);
    }
}
