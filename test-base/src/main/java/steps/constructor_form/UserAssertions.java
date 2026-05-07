package steps.constructor_form;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.constructorForm.UserInfo;
import models.user.LoadTestUser;
import org.assertj.core.api.SoftAssertions;

import java.util.Collection;
import java.util.UUID;

import static data.enums.constructorForm2.DataKey.USER_SCHEMA;
import static helpers.constructorForm.DataValueProviderConstructorForm2.json;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class UserAssertions {

    private static final LoadTestUser LCS_AUTOTESTS = new LoadTestUser(12);

    public static void checkUserIfo(@Param(mode = HIDDEN) UserInfo actualUser) {
        step(format("Проверить, что тело ответа содержит имя, логин, email пользователя %s", LCS_AUTOTESTS.getLogin()), () -> {
            assertThat(actualUser.getUserData().getLogin())
                    .overridingErrorMessage("Ожидался логин %s, но был %s", LCS_AUTOTESTS.getLogin(),
                            actualUser.getUserData().getLogin())
                    .isEqualTo(LCS_AUTOTESTS.getLogin());
        });
    }

    public static void checkAuthorizationUserInfo(@Param(mode = HIDDEN) UserInfo actualUserInfo,
                                                  String expectedUserName,
                                                  String expectedLogin,
                                                  String expectedGivenName,
                                                  String expectedFamilyName,
                                                  String expectedEmail) {

        step(String.format("Проверить данные пользователя %s", expectedUserName), () -> {

            SoftAssertions softly = new SoftAssertions();

            String actualUserName = actualUserInfo.getUserData().getName();
            String actualLogin = actualUserInfo.getUserData().getLogin();
            String actualGivenName = actualUserInfo.getUserData().getGivenName();
            String actualFamilyName = actualUserInfo.getUserData().getFamilyName();
            String actualEmail = actualUserInfo.getUserData().getEmail();

            softly.assertThat(actualUserName)
                    .as("userName пользователя %s: ожидаемое = %s, фактическое = %s",
                            expectedUserName, expectedUserName, actualUserName)
                    .isEqualTo(expectedUserName);

            softly.assertThat(actualLogin)
                    .as("login пользователя %s: ожидаемое = %s, фактическое = %s",
                            expectedUserName, expectedLogin, actualLogin)
                    .isEqualTo(expectedLogin);

            softly.assertThat(actualGivenName)
                    .as("givenName пользователя %s: ожидаемое = %s, фактическое = %s",
                            expectedUserName, expectedGivenName, actualGivenName)
                    .isEqualTo(expectedGivenName);

            softly.assertThat(actualFamilyName)
                    .as("familyName пользователя %s: ожидаемое = %s, фактическое = %s",
                            expectedUserName, expectedFamilyName, actualFamilyName)
                    .isEqualTo(expectedFamilyName);

            softly.assertThat(actualEmail)
                    .as("email пользователя %s: ожидаемое = %s, фактическое = %s",
                            expectedUserName, expectedEmail, actualEmail)
                    .isEqualTo(expectedEmail);

            softly.assertAll();
        });
    }

    public static void checkUserDataByIdentificator(@Param(mode = HIDDEN) UserDto actualUserInfo,
                                                    Collection<String> expectedRoles, String expectedUserName,
                                                    String expectedEmail, String expectedDisplayName,
                                                    String expectedFirstName, String expectedLastName) {
        step(String.format("Проверить данные пользователя %s", expectedUserName), () -> {

            softAssertions()
                    .assertThat(actualUserInfo.getRoles())
                    .as("Ожидаемые роли пользователя %s, фактические роли - %s", expectedUserName, actualUserInfo.getRoles())
                    .containsExactlyInAnyOrderElementsOf(expectedRoles);

            softAssertions()
                    .assertThat(actualUserInfo.getUserName())
                    .as("Ожидаемое имя пользователя %s, фактическое имя - %s",
                            expectedUserName, actualUserInfo.getUserName())
                    .isEqualTo(expectedUserName);

            softAssertions()
                    .assertThat(actualUserInfo.getEmail())
                    .as("Ожидаемая почта для пользователя %s - %s, фактическая почта - %s",
                            expectedUserName, expectedEmail, actualUserInfo.getEmail())
                    .isEqualTo(expectedEmail);

            softAssertions()
                    .assertThat(actualUserInfo.getDisplayName())
                    .as("Ожидаемое отображаемое имя для пользователя %s, фактическое отображаемое имя - %s",
                            expectedDisplayName, actualUserInfo.getDisplayName())
                    .isEqualTo(expectedDisplayName);

            softAssertions()
                    .assertThat(actualUserInfo.getFirstName())
                    .as("Ожидаемое имя для пользователя %s, фактическое  имя - %s",
                            expectedFirstName, actualUserInfo.getFirstName())
                    .isEqualTo(expectedFirstName);

            softAssertions()
                    .assertThat(actualUserInfo.getLastName())
                    .as("Ожидаемая фамилия для пользователя %s, фактическая фамилия - %s",
                            expectedLastName, actualUserInfo.getLastName())
                    .isEqualTo(expectedLastName);

            assertAll();
        });
    }

    public static void checkUserData(
            UserDto actualUser,
            Collection<String> expectedRoles,
            String expectedUserName,
            String expectedEmail,
            String expectedDisplayName,
            String expectedFirstName,
            String expectedLastName
    ) {
        step(String.format("Проверить данные пользователя %s", expectedUserName), () -> {

            assertSoftly(softly -> {

                softly.assertThat(actualUser.getUserName())
                        .as("userName пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedUserName,
                                actualUser.getUserName())
                        .isEqualTo(expectedUserName);

                softly.assertThat(actualUser.getEmail())
                        .as("email пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedEmail,
                                actualUser.getEmail())
                        .isEqualTo(expectedEmail);

                softly.assertThat(actualUser.getDisplayName())
                        .as("displayName пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedDisplayName,
                                actualUser.getDisplayName())
                        .isEqualTo(expectedDisplayName);

                softly.assertThat(actualUser.getFirstName())
                        .as("firstName пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedFirstName,
                                actualUser.getFirstName())
                        .isEqualTo(expectedFirstName);

                softly.assertThat(actualUser.getLastName())
                        .as("lastName пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedLastName,
                                actualUser.getLastName())
                        .isEqualTo(expectedLastName);

                softly.assertThat(actualUser.getRoles())
                        .as("roles пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                expectedRoles,
                                actualUser.getRoles())
                        .containsExactlyInAnyOrderElementsOf(expectedRoles);

                softly.assertThat(actualUser.getIsEnabled())
                        .as("isEnabled пользователя %s: ожидаемое = true, фактическое = %s",
                                expectedUserName,
                                actualUser.getIsEnabled())
                        .isTrue();

                softly.assertThat(actualUser.getDiscriminator())
                        .as("discriminator пользователя %s: ожидаемое = %s, фактическое = %s",
                                expectedUserName,
                                "ExtendedUserDto",
                                actualUser.getDiscriminator())
                        .isEqualTo("ExtendedUserDto");

                softly.assertThat(actualUser.getId())
                        .as("id пользователя %s: значение не должно быть пустым, фактическое = %s",
                                expectedUserName,
                                actualUser.getId())
                        .isNotBlank();

                softly.assertThat(isValidUuid(actualUser.getId()))
                        .as("id пользователя %s должен быть UUID, фактическое = %s",
                                expectedUserName,
                                actualUser.getId())
                        .isTrue();
            });
        });
    }

    private static boolean isValidUuid(String value) {
        try {
            UUID uuid = UUID.fromString(value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    @Step("Проверить схему ответа пользователя")
    public static void checkUserResponseSchema(Response response) {
        String schema = json(USER_SCHEMA);
        response.then()
                .assertThat()
                .body(matchesJsonSchema(schema));
    }
}

