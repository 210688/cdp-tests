package api.steps.constructorForm2;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.constructorForm.ExtendedUserDto;

import java.util.List;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class PermissionsSteps {

    public static String getUserIdByLogin(String userName) {
        return step(format("Получить id пользователя с логином '%s'", userName), () -> {
            Response response = givenAs()
                    .get(SEARCH_USERS_FOR_LOGIN.getUrlWithParams(userName))
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), 200);

            List<ExtendedUserDto> users = response.as(new TypeRef<>() {});

            return findUserByLogin(users, userName).getId();

        });
    }

    private static ExtendedUserDto findUserByLogin(List<ExtendedUserDto> users, String userName) {
        return step(format("Проверить, что найден пользователь с логином '%s'", userName), () -> {
            ExtendedUserDto user = users.stream()
                    .filter(item -> userName.equals(item.getUserName()))
                    .findFirst()
                    .orElse(null);

            assertThat(user)
                    .as("Пользователь с логином '%s' должен присутствовать в ответе", userName)
                    .isNotNull();

            return user;
        });
    }

    public static Response deleteAccessGroupToUser(String userId, List<String> roles, int expectedStatusCode) {
        return step(format("Снять группу доступа %s c тестового пользователя", userId), () -> {
            String url = DELETE_ROLES_FROM_USER.getUrlWithParams(userId);

             Response response = givenAs()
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

             Response response = givenAs()
                    .body(roles)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response;
        });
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

    public static void checkUserHasNoAccessGroups(UserDto userDto) {
        String userName = userDto.getUserName();
        List<String> currentGroups = userDto.getRoles();

        step(String.format("Проверить группы доступа у пользователя %s", userName), () -> {
            assertThat(currentGroups)
                    .as("У пользователя '%s' не должно быть групп доступа", userName)
                    .isEmpty();
        });
    }

    public static void checkGroupAddedForUser(
            UserDto userDto,
            String expectedGroup
    ) {
        String userName = userDto.getUserName();
        List<String> currentGroups = userDto.getRoles();

        step(format(
                "Проверить наличие группы '%s' у пользователя '%s'",
                expectedGroup,
                userName
        ), () -> {
            assertThat(currentGroups)
                    .as(
                            "У пользователя '%s' должна присутствовать группа '%s'",
                            userName,
                            expectedGroup
                    )
                    .contains(expectedGroup);
        });
    }

    public static void checkGroupRemovedForUser(
            UserDto userDto,
            String expectedGroup
    ) {
        String userName = userDto.getUserName();
        List<String> currentGroups = userDto.getRoles();

        step(format(
                "Проверить отсутствие группы '%s' у пользователя '%s'",
                expectedGroup,
                userName
        ), () -> {
            assertThat(currentGroups)
                    .as(
                            "У пользователя '%s' не должна присутствовать группа '%s'",
                            userName,
                            expectedGroup
                    )
                    .doesNotContain(expectedGroup);
        });
    }
}