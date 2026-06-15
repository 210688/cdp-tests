package api.steps.constructorForm2.userInfo;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.*;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.GET_ALL_USERS;
import static data.endpoints.ConstructorFormEndpoint.GET_USERS_FOR_ROLE;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class UserInfoSteps {

    public static List<Map<String, Object>> getAllUsersListFromConstructorForm() {
       return step("Получить список всех пользователей в Конструкторе Форм", () -> {
             Response response = givenAs()
                    .get(GET_ALL_USERS.getUrl())
                    .then()
                     .log().all()
                    .statusCode(200)
                    .extract().response();
            return response.jsonPath().getObject("", new TypeRef<>() {
            });
        });
    }

    public static Response getAllUsersListWithSchema() {
        return step("Получить список всех пользователей", () -> {
            Response response = givenAs()
                    .get(GET_ALL_USERS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), 200);
            return response;
        });
    }

    public static List<Map<String, Object>> getListUserFromNotRoles(String userRoles) {
        return step("Получить список пользователей с несуществующей ролью", () -> {
            Response response = givenAs()
                    .get(GET_USERS_FOR_ROLE.getUrlWithParams(userRoles))
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.jsonPath().getObject("", new TypeRef<>() {
            });
        });
    }

    public static void verifyUsersResponse(List<Map<String, Object>> users) {
        step("Проверить структуру списка пользователей", () -> {

            assertThat(users)
                    .as("Список пользователей не пустой")
                    .isNotEmpty();

            Set<String> ids = new HashSet<>();
            Set<String> usernames = new HashSet<>();

            for (Map<String, Object> user : users) {
                String id = (String) user.get("id");
                assertThat(ids)
                        .as("Проверить уникальность id: " + id)
                        .doesNotContain(id);
                ids.add(id);

                String userName = (String) user.get("userName");
                assertThat(usernames)
                        .as("Проверить уникальность userName: " + userName)
                        .doesNotContain(userName);
                usernames.add(userName);
            }

            List<Map<String, Object>> sampleUsers = new ArrayList<>(users);
            Collections.shuffle(sampleUsers);
            int sampleSize = Math.min(5, sampleUsers.size());

            SoftAssertions softly = new SoftAssertions();

            for (int i = 0; i < sampleSize; i++) {
                Map<String, Object> user = sampleUsers.get(i);

                softly.assertThat(user)
                        .as("Проверить наличие всех обязательных полей у пользователя с индексом " + i)
                        .containsKeys(
                                "roles", "userName", "email", "displayName",
                                "firstName", "lastName", "id", "isEnabled"
                        );

                softly.assertThat(user.get("roles"))
                        .as("Проверить, что roles является списком у пользователя с индексом " + i)
                        .isInstanceOf(List.class);

                softly.assertThat(user.get("isEnabled"))
                        .as("Проверить, что isEnabled является Boolean у пользователя с индексом " + i)
                        .isInstanceOf(Boolean.class);
            }
            softly.assertAll();
        });
    }

    public static void verifyUsersListIsEmptyForRole(List<Map<String, Object>> users, String roleName) {
        step("Проверить, что с несуществующей ролью возвращается пустой список пользователей " + roleName, () -> {
            assertThat(users)
                    .as("Список пользователей для роли " + roleName + " должен быть пустым")
                    .isEmpty();
        });
    }


}