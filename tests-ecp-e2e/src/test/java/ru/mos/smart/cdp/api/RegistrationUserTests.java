package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.helpers.annotations.Defect;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.mdm.MessageErrorUserRegistration;
import ru.mos.smart.models.profileUser.UserAttributes;
import ru.mos.smart.models.profileUser.UserData;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static ru.mos.smart.api.steps.cdp.userProfile.UserProfileSteps.checkRegisterWithRequiredField;
import static ru.mos.smart.api.steps.cdp.userProfile.UserProfileSteps.errorMessageCreateUser;
import static ru.mos.smart.utils.DataUtils.generateRandomEmailAddress;
import static ru.mos.smart.utils.DataUtils.generateRandomPhoneNumber;
import static ru.mos.smart.utils.ErrorMessageApi.*;
import static ru.mos.smart.utils.RandomSnils.generateRandomSnils;

@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class RegistrationUserTests {
    UserData userData = new UserData();
    String login = userData.getLogin();
    String displayName = userData.getDisplayName();
    String job = userData.getJob();
    String organization = userData.getOrganization();

    @Test
    @Defect({"https://pm-smart.mos.ru/browse/CDP-1372"})
    @AllureId("22053")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"ФИО\"")
    @Description("Проверить отображение сообщения \"Не указано ФИО пользователя\"")
    void checkRegisterWithRequiredFieldFio() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setCn(displayName)
                .setSn(displayName)
                .setGivenName(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddress())
                .setTelephoneNumber(generateRandomPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration fioList = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(fioList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIO.content);
    }

    @Test
    @AllureId("22115")
    @Defect({"https://pm-smart.mos.ru/browse/CDP-1372"})
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Идентификатор пользователя\"")
    @Description("Проверить отображение сообщения \"Не указан идентификатор пользователя\"")
    void checkRegisterWithRequiredFieldUid() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setCn(displayName)
                .setSn(displayName)
                .setGivenName(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddress())
                .setTelephoneNumber(generateRandomPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration uidList = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(uidList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_UID.content);
    }

    @Test
    @Defect({"https://pm-smart.mos.ru/browse/CDP-1372"})
    @AllureId("22057")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"СНИЛС\"")
    @Description("Проверить отображение сообщение \"Не указан СНИЛС пользователя\"")
    void checkRegisterWithRequiredFieldSnils() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setMail(generateRandomEmailAddress())
                .setTelephoneNumber(generateRandomPhoneNumber())
                .setOrgDn(organization);

        MessageErrorUserRegistration snils = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(snils, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_SNILS.content);
    }

    @Test
    @Defect({"https://pm-smart.mos.ru/browse/CDP-1372"})
    @AllureId("22056")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля  \"Должность\"")
    @Description("Проверить отображение сообщения \"Не указана Должность пользователя\"")
    void checkRegisterWithRequiredFieldJob() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName("Тестовый")
                .setSn("Пользователь")
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddress())
                .setTelephoneNumber(generateRandomPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration job = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(job, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_TITLE.content);
    }

    @Test
    @AllureId("22054")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Электронная почта\"")
    @Description("Проверить отображение сообщения \"Не указан адрес электронной почты пользователя\"")
    void checkRegisterWithRequiredFieldEmail() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setTelephoneNumber(generateRandomPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration emailList = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(emailList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_EMAIL.content);
    }

    @Test
    @Defect({"https://pm-smart.mos.ru/browse/CDP-1372"})
    @AllureId("22055")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Телефон\"")
    @Description("Проверить отображение сообщения \"Не указан телефон пользователя\"")
    void checkRegisterWithRequiredFieldPhone() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddress())
                .setOrgDn(organization);
        MessageErrorUserRegistration phone = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(phone, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_PHONE.content);
    }
}
