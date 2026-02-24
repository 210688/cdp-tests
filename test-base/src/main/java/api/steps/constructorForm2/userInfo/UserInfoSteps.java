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
                    .log().all()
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

    public static void assertUsersSchema(Response response) throws IOException {
        String schema = readStringFromFile(getDocumentValueCF("USER_SCHEMA"));
        step("Проверить соответствие JSON Schema", () ->
                response.then()
                        .assertThat()
                        .body(matchesJsonSchemaInClasspath(schema))
        );
    }

/*    public static void verifyUsersResponse(List<Map<String, Object>> users) {
        step("Проверить список пользователей: не пустой, уникальные id и userName, обязательные поля и корректные типы", () -> {

            assertThat(users)
                    .as("Список пользователей не пустой")
                    .isNotNull()
                    .isNotEmpty();

            Set<String> ids = new HashSet<>();
            Set<String> usernames = new HashSet<>();

            SoftAssertions softly = new SoftAssertions();

            for (int i = 0; i < users.size(); i++) {
                Map<String, Object> user = users.get(i);

                softly.assertThat(user)
                        .as("User[" + i + "] содержит обязательные поля")
                        .containsKeys("id", "userName");

                Object idObj = user.get("id");
                softly.assertThat(idObj)
                        .as("User[" + i + "].id тип String и не пустой")
                        .isInstanceOf(String.class);
                if (idObj instanceof String id) {
                    softly.assertThat(id).as("User[" + i + "].id не пустой").isNotBlank();
                    softly.assertThat(ids.add(id)).as("id уникален: " + id).isTrue();
                }

                Object userNameObj = user.get("userName");
                softly.assertThat(userNameObj)
                        .as("User[" + i + "].userName тип String и не пустой")
                        .isInstanceOf(String.class);
                if (userNameObj instanceof String userName) {
                    softly.assertThat(userName).as("User[" + i + "].userName не пустой").isNotBlank();
                    softly.assertThat(usernames.add(userName)).as("userName уникален: " + userName).isTrue();
                }
            }

            int sampleSize = Math.min(5, users.size());
            for (int i = 0; i < sampleSize; i++) {
                Map<String, Object> user = users.get(i);

                softly.assertThat(user)
                        .as("User sample[" + i + "] содержит обязательные поля")
                        .containsKeys("roles", "userName", "email", "displayName",
                                "firstName", "lastName", "id", "isEnabled");

                softly.assertThat(user.get("roles"))
                        .as("User sample[" + i + "].roles это List")
                        .isInstanceOf(List.class);

                softly.assertThat(user.get("isEnabled"))
                        .as("User sample[" + i + "].isEnabled это Boolean")
                        .isInstanceOf(Boolean.class);
            }

            softly.assertAll();
        });
    }*/
}

