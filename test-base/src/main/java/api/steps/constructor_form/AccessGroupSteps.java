package api.steps.constructor_form;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

public class AccessGroupSteps {

    @Step("Проверить, что у пользователя '{userName}' удалилась группа доступа '{groupName}'")
    public static void checkAccessGroupRemoved(String userName, String groupName, Response response) {
        Boolean result = Boolean.valueOf(response.asString().trim());
        assertThat(result)
                .as("Группа доступа '%s' была снята с  пользователя '%s'", groupName, userName)
                .isTrue();
    }

    @Step("Проверить, что у пользователя '{userName}' добавилась группа доступа '{groupName}'")
    public static void checkAccessGroupAdded(String userName, String groupName, Response response) {
        Boolean result = Boolean.valueOf(response.asString().trim());
        assertThat(result)
                .as("Группа доступа '%s' добавлена пользователю '%s'", groupName, userName)
                .isTrue();
    }
}
