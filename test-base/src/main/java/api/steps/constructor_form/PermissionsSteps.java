package api.steps.constructor_form;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.cdp_2.UserDto;

import java.util.List;

import static authorization.spec.cdp_2.AuthorizationSpec.givenServiceUser;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class PermissionsSteps {


    public String searchUserForConstructorForm(String userName, int expectedStatusCode) {
        return step(format("Поиск пользователя %s в Конструкторе Форм", userName), () -> {
            String url = SEARCH_USERS_FOR_USER_NAME.getUrlWithParams(userName); // TODO: API bug — Swagger описывает object, фактически возвращается array.
            // После фикса бэка заменить на response.as(ExtendedUserDto.class)

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            List<String> ids = response.jsonPath().getList("id");
            if (ids == null || ids.isEmpty()) {
                throw new AssertionError("Пользователь с логином " + userName + " не найден");
            }

            return ids.get(0);
        });
    }

    public static Response deleteAccessGroupToUser(String userId, List<String> roles, int expectedStatusCode) {
        return step(format("Снять группу доступа %s c тестового пользователя", userId), () -> {
            String url = DELETE_ROLES_FROM_USER.getUrlWithParams(userId);

            Response response = givenServiceUser()
                    .body(roles)
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response;
        });
    }

    public static Response addAccessGroupToUser(String userId, List<String> roles, int expectedStatusCode) {
        return step(format("Добавить группу доступа %s пользователю", roles), () -> {
            String url = ADD_ROLES_TO_USER.getUrlWithParams(userId);

            Response response = givenServiceUser()
                    .body(roles)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response;
        });
    }



    @Step("Проверить, что у тестового пользователя удалилась группа доступа 'Внешние пользователи' ")
    public static void checkSuccessfulRemoveAccessGroup(Response response) {
        Boolean result = Boolean.valueOf(response.asString().trim());
        assertThat(result)
                .as("Удаление группы доступа у тестового пользователя должно вернуть true")
                .isTrue();
    }

    public static void checkAccessGroupRemovedForUserName(UserDto userDto, String removedGroup, String remainingGroup) {
        String userName = userDto.getUserName();

        step(String.format("Проверить что после снятия группы доступа '%s' у пользователя %s осталась только группа доступа '%s'",
                removedGroup, userName, remainingGroup), () -> {

            List<String> currentGroups = userDto.getRoles();

            assertThat(currentGroups)
                    .as("Группа доступа '%s' должна быть снята с пользователя %s", removedGroup, userName)
                    .doesNotContain(removedGroup);

            assertThat(currentGroups)
                    .as("Группа доступа '%s' должна остаться у пользователя %s", remainingGroup, userName)
                    .contains(remainingGroup);

            assertThat(currentGroups)
                    .as("У пользователя %s должна остаться одна группа доступа '%s'", userName, remainingGroup)
                    .hasSize(1);

            assertThat(currentGroups)
                    .as("У пользователя %s должна остаться только группа доступа '%s'", userName, remainingGroup)
                    .containsExactly(remainingGroup);
        });
    }

    public static void checkGroupExistsForUser(
            UserDto userDto,
            String requiredGroup,
            String secondExpectedGroup) {

        String userName = userDto.getUserName();
        List<String> currentGroups = userDto.getRoles();
        step(String.format("Проверить группы доступа пользователя %s", userName), () -> {

            assertThat(currentGroups)
                    .as("У пользователя %s должны быть группы доступа '%s' и '%s'",
                            userName, requiredGroup, secondExpectedGroup)
                    .contains(requiredGroup, secondExpectedGroup);

            assertThat(currentGroups)
                    .as("У пользователя %s должно быть ровно 2 группы", userName)
                    .hasSize(2);
        });
    }

    public static void checkGroupAddForUser(UserDto userDto) {

        String userName = userDto.getUserName();
        List<String> currentGroups = userDto.getRoles();
        step(String.format("Проверить группы доступа пользователя %s", userName), () -> {
            assertThat(currentGroups)
                    .as("У пользователя %s должно быть ровно 0 групп", userName)
                    .hasSize(0);
        });
    }
}