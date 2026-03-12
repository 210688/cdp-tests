package api.steps.constructorForm2.userInfo;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.ConstructorFormEndpoint.GET_ALL_USERS;
import static data.endpoints.ConstructorFormEndpoint.GET_USERS_FOR_ROLE;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;

public class UserInfoSteps {

    public static List<Map<String, Object>> getAllUsersListFromConstructorForm() {
        return step("Получить список всех пользователей в Конструкторе Форм", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(GET_ALL_USERS.getUrl())
                    .then()
                    .statusCode(200)
                    .extract().response();
            return response.jsonPath().getObject("", new TypeRef<>() {
            });
        });
    }

    public static Response getAllUsersListWithSchema() {
        return step("Получить список всех пользователей (с проверкой schema)", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(GET_ALL_USERS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), 200);
            return response;
        });
    }

    public static List<Map<String, Object>> getUsersForRole(String userRoles) {
        return step(String.format("Получить список с ролью %s", userRoles), () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(GET_USERS_FOR_ROLE.getUrlWithParams(userRoles))
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.jsonPath().getObject("", new TypeRef<>() {
            });
        });
    }

    public static void verifyUsersHaveRoleAdministrator(List<Map<String, Object>> users, String roleName) {
        step("Проверить, что с несуществующей ролью возвращается пустой список пользователей " + roleName, () -> {
            assertThat(users)
                    .as("Список пользователей для роли " + roleName + " должен быть пустым")
                    .isEmpty();
        });
    }

    public static void assertUserListSchema(Response response) throws IOException {
        String schema = readStringFromFile(getDocumentValueCF("USER_SCHEMA"));
        step("Проверить соответствие ответа схемe пользователей", () ->
                response.then()
                        .assertThat()
                        .body(matchesJsonSchemaInClasspath(schema))
        );
    }
}

