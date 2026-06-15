package api.steps.constructorForm2;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.cdp_2.UserRegistrationRequest;
import org.assertj.core.api.SoftAssertions;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.CREATE_USER;
import static data.endpoints.ConstructorFormEndpoint.DELETE_USER;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationSteps {

    public static Response registryNewUser(UserRegistrationRequest userDto, int expectedStatus) {
        return step("Зарегистрировать нового  пользователя в Конструктор Форм", () -> {
            String url = CREATE_USER.getUrl();

            Response response = givenAs()
                    .body(userDto)
                    .log().body()
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatus);
            return response;
        });
    }

    public static Boolean deleteUser(String userId, int expectedStatus) {
        return step("Удалить пользователя после регистрации", () -> {
            String url = DELETE_USER.getUrlWithParams(userId);
            Response response = givenAs()
                    .delete(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatus);
            return extractBooleanResponse(response);
        });
    }

    @Step("Удалить пользователя после регистрации")
    public static void deleteUserIfExists(String userId) {
        if (userId == null) {
            return;
        }

        Boolean deleted = deleteUser(userId, 200);
        checkSuccessfulDelete(deleted);
    }

    @Step("Проверить данные зарегистрированного пользователя")
    public static void checkSuccessfulRegistration(UserDto actualUser, UserDto expectedUser) {

        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(actualUser)
                .as("Ответ пользователя")
                .isNotNull();

        softly.assertThat(actualUser.getId())
                .as("ID пользователя должен быть заполнен")
                .isNotBlank();

        softly.assertThat(actualUser.getDiscriminator())
                .as("discriminator")
                .isEqualTo("ExtendedUserDto");

        softly.assertThat(actualUser.getUserName())
                .as("userName")
                .isEqualToIgnoringCase(expectedUser.getUserName());

        softly.assertThat(actualUser.getEmail())
                .as("email")
                .isEqualTo(expectedUser.getEmail());

        softly.assertThat(actualUser.getFirstName())
                .as("firstName")
                .isEqualTo(expectedUser.getFirstName());

        softly.assertThat(actualUser.getLastName())
                .as("lastName")
                .isEqualTo(expectedUser.getLastName());

        softly.assertThat(actualUser.getPhoneNumber())
                .as("phoneNumber")
                .isEqualTo(expectedUser.getPhoneNumber());

        softly.assertThat(actualUser.getDisplayName())
                .as("displayName")
                .isEqualTo(
                        expectedUser.getFirstName() + " " + expectedUser.getLastName()
                );

        softly.assertThat(actualUser.getIsEnabled())
                .as("isEnabled")
                .isTrue();

        softly.assertThat(actualUser.getRoles())
                .as("roles")
                .isEmpty();

        softly.assertAll();
    }

    @Step("Проверить успешную регистрацию пользователя")
    public static void checkSuccessfulRegistration(Response response, int expectedStatus) {

        checkStatusCode(response.statusCode(), expectedStatus);

        Boolean result = extractBooleanResponse(response);

        assertThat(result)
                .as("Пользователь должен быть зарегистрирован")
                .isTrue();
    }

    @Step("Проверить, что пользователь успешно удален из системы")
    public static void checkSuccessfulDelete(Boolean result) {
        assertThat(result)
                .as("Пользователь должен быть удален")
                .isTrue();
    }

    private static Boolean extractBooleanResponse(Response response) {
        String body = response.getBody().asString();

        assertThat(body)
                .as("Тело ответа не должно быть пустым")
                .isNotBlank();

        String normalizedBody = body.trim();

        assertThat(normalizedBody)
                .as("Ожидался boolean ответ. Фактическое тело ответа: %s", body)
                .matches("true|false");

        return Boolean.parseBoolean(normalizedBody);
    }
}
