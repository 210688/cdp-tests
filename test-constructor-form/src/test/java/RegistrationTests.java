import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.profileUser.UserData;
import models.cdp_2.UserDto;
import models.cdp_2.UserRegistrationRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.DataUtils;
import utils.PasswordUtils;

import static api.steps.cdp_2.RegistrationSteps.checkSuccessfulRegistration;
import static api.steps.cdp_2.RegistrationSteps.registryUser;
import static api.steps.cdp_2.UserSteps.getUserByUserName;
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
    //@AllureId("31117")
    @Tags({@Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Регистрация пользователя в системе 'ЕЦП 2.0' ")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе 'ЕЦП 2.0' ")
    public void shouldRegisterUser() {

        UserDto user = UserDto.builder()
                .discriminator("UserDto")
                .userName(userName)
                .email(email)
                .displayName(displayName)
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .isEnabled(true)
                .build();

        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .user(user)
                .password(password)
                .build();
        Response response = registryUser(request, 200);
        checkSuccessfulRegistration(response);
        getUserByUserName(userName, 200);
    }
}