package steps;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.cdp.UserModelItem;
import models.cdp.roles.RoleModelItem;

import java.util.List;

import static authorization.AuthorizationSpec.getAuthorizationBearTokenForCdp;
import static data.endpoints.Cdp2Endpoint.GET_ALL_ROLES;
import static data.endpoints.Cdp2Endpoint.GET_USER_LIST;
import static helper.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class CdpSteps {
    private static final RequestSpecification authBearerTokenCdp;

    static {
        authBearerTokenCdp = getAuthorizationBearTokenForCdp();
    }

    public static List<UserModelItem> getListUserInOrganization(int httpStatusCode) {
        String newValue = "Эксплуатирующая организация (ЭО)";
        String url = GET_USER_LIST.getUrlNewValue(newValue);
        return step("Получить список пользователей в группе 'Эксплуатирующая организация' ", () -> {
            Response response = authBearerTokenCdp
                    .log().all()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.jsonPath().getList("", UserModelItem.class);
        });
    }

    public static RoleModelItem[] listRoles(int httpStatusCode) {
        return step("Получить список всех доступных групп и пользователей входящих в эти группы в ЕЦП 2.0", () -> {
            Response response = authBearerTokenCdp
                    .get(GET_ALL_ROLES.getUrl())
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RoleModelItem[].class);
        });
    }
}
