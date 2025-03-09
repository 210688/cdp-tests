import helper.junit.Annotation;
import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import models.cdp.UserModelItem;
import models.cdp.roles.RoleModelItem;
import org.junit.jupiter.api.*;

import java.util.List;

import static authorization.AuthorizationSpec.getAuthorizationBearTokenForCdp;
import static helper.BaseApiSteps.checkStatusCode;
import static steps.AssertionService.checkUserInGroup;
import static steps.AssertionService.checkUserInfo;
import static steps.CdpSteps.getListUserInOrganization;
import static steps.CdpSteps.listRoles;

public class RegressionCdp2Tests {

    @Test
    @Disabled
    @Annotation("ЕЦП 2.0")
    void getSource() {
        Response response = getAuthorizationBearTokenForCdp()
                .get("camunda7-integration/api/CamundaDataSources/GetSources")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }

    @Test
    @Disabled
    @Annotation("ЕЦП 2.0")
    @AllureId("23675")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    @DisplayName("Пользователь 'cdp_autotest' входит в группу 'Эксплуатирующая организация' ")
    @Description("Проверить, что пользователь 'cdp_autotest' присутствует в группе 'Эксплуатирующая организация'")
    void checkUserInOrganizationEo() {
        List<UserModelItem> userModelList = getListUserInOrganization(200);
        checkUserInfo(userModelList,
                "cdp_autotest",
                "autotest@krlb.ru",
                "Пользователь Автотест",
                "Пользователь",
                "Автотест");
    }

    @Test
    @Disabled
    @Annotation("ЕЦП 2.0")
    @AllureId("28642")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    @DisplayName("Наличие пользователя 'cdp_autotest' в группе с ролью 'Эксплуатирующая организация' ")
    @Description("Проверить, что пользователь 'cdp_autotest' есть в группе с ролью'Эксплуатирующая организация'")
    void checkUserInGroupEo() {
        RoleModelItem[] roleModelItems = listRoles(200);
        checkUserInGroup(
                List.of(roleModelItems),
                "cdp_autotest",
                "Эксплуатирующая организация (ЭО)"
        );
    }
}
