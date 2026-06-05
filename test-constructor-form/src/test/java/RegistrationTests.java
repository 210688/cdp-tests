import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.cdp_2.UserRegistrationRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.constructorForm2.RegistrationSteps.*;
import static api.steps.constructorForm2.UserSteps.getUserByUserName;
import static utils.DataUtils.*;
import static utils.PasswordUtils.generateValidPassword;

@ServiceUser
public class RegistrationTests {

    private final String userName = generateRandomUsernameEn();
    private final String displayName = generateRandomUsername(LOCALE_RU);
    private final String firstName = generateRandomFirstName(LOCALE_RU);
    private final String lastName = generateRandomLastName(LOCALE_RU);
    private final String phoneNumber = generateRuPhoneNumber();
    private final String password = generateValidPassword();
    private final String email = generateRandomEmailAddressEn();


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Регистрация")
    @Owner("Soldatov")
    @Layer("api")
    @AllureId("32689")
    @Tags({@Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Зарегистрировать нового пользователя в системе 'ЕЦП 2.0'")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе 'ЕЦП 2.0' ")
    public void shouldRegisterUser() {

        String userId = null;

        try {

            UserDto user = UserDto.builder()
                    .discriminator("UserDto")
                    .userName(userName)
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .phoneNumber(phoneNumber)
                    .isEnabled(true)
                    .build();

            UserRegistrationRequest request = UserRegistrationRequest.builder()
                    .user(user)
                    .password(password)
                    .build();

            Response response = registryNewUser(request, 200);

            checkSuccessfulRegistration(response, 200);

            UserDto actualUser = getUserByUserName(userName, 200);

            checkSuccessfulRegistration(actualUser, user);

            userId = actualUser.getId();

        } finally {

            if (userId != null) {
                Boolean deleted = deleteUser(userId, 200);
                checkSuccessfulDelete(deleted);

            }
        }
    }
}