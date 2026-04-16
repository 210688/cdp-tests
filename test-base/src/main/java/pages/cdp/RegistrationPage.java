package pages.cdp;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.longTimeout;

public class RegistrationPage {

    private final SelenideElement loginInput = $(byName("acc")),
            fioInput = $(byName("fio")),
            snilsInput = $(byName("snls")),
            jobInput = $(byName("arvo")),
            emailInput = $(byName("eml")),
            phoneInput = $(byName("phn")),
            phoneInnInput = $(byName("phninn")),
            phoneMbInput = $(byName("phnmb")),
            cabinetInput = $(byName("cab")),
            searchInput = $(byName("search")),
            genderInput = $("option[value='1']"),
            otdelInput = $(byName("dep")),
            saveButton = $("button[class='btn btn-primary has-spinner']"),
            errorRequiredFieldsAreNotFilledInIsDisplayed = $(byText("Не заполнены обязательные поля")),
            regErrorMessage = $("div[aria-label]"),
            errorIncorrectEmail = $(".toast-container");

    public RegistrationPage setRequiredFields(String login, String fio, String snils, String job, String email, String phone, String organization) {
        step("Заполнить обязательные поля для регистрации(Учетное имя, ФИО, СНИЛС, Должность, Электронная почта, Телефон, Организация)", () -> {
            enterLogin(login);
            enterFio(fio);
            enterSnils(snils);
            enterJob(job);
            enterEmail(email);
            enterPhone(phone);
            enterOrganization(organization);
        });
        return this;
    }

    public RegistrationPage setAllFields(String login, String fio, String otdel, String snils, String job, String email, String phone, String phoneInn, String phoneMb, String cabinet, String organization) {
        step("Заполнить все поля для регистрации", () -> {
            enterLogin(login);
            enterFio(fio);
            enterGender();
            enterOtdel(otdel);
            enterSnils(snils);
            enterJob(job);
            enterEmail(email);
            enterPhone(phone);
            enterPhoneInn(phoneInn);
            enterPhoneMb(phoneMb);
            enterCabinet(cabinet);
            enterOrganization(organization);
        });
        return this;
    }

    public void checkRequiredFields(String login, String fio, String snils, String job, String email, String organization) {
        step("Проверить заполнение обязательных полей(Учетное имя, ФИО, СНИЛС, Должность, Электронная почта, Телефон, Организация)", () -> {
            checkLoginUserInProfile(login);
            checkFioUserInProfile(fio);
            checkSnilsUserInProfile(snils);
            checkJobUserInProfile(job);
            checkEmailUserInProfile(email);
            //checkPhoneUserInProfile(phone);
            checkOrganizationUserInProfile(organization);
        });
    }

    @Step("Заполнить поле Учетное имя: \"{login}\" ")
    public void enterLogin(String login) {
        loginInput.setValue(login);
    }

    @Step("Заполнить поле ФИО: \"{fio}\" ")
    public void enterFio(String fio) {
        fioInput.setValue(fio);
    }

    @Step("Заполнить поле Пол")
    public void enterGender() {
        genderInput.click();
    }

    @Step("Заполнить поле Название отдела: \"{otdel}\" ")
    public void enterOtdel(String otdel) {
        otdelInput.setValue(otdel);
    }

    @Step("Заполнить поле снилс: \"{snils}\" ")
    public void enterSnils(String snils) {
        snilsInput.setValue(snils);
    }

    @Step("Заполнить поле должность: \"{job}\" ")
    public void enterJob(String job) {
        jobInput.setValue(job);
    }

    @Step("Заполнить поле электронную почту: \"{email}\" ")
    public void enterEmail(String email) {
        emailInput.setValue(email);
    }

    @Step("Заполнить поле Телефон: \"{phone}\" ")
    public void enterPhone(String phone) {
        phoneInput.setValue(phone);
    }

    @Step("Заполнить поле Телефон (внутренний): \"{phoneInn}\" ")
    public void enterPhoneInn(String phoneInn) {
        phoneInnInput.setValue(phoneInn);
    }

    @Step("Заполнить поле Телефон (мобильный): \"{phoneMb}\" ")
    public void enterPhoneMb(String phoneMb) {
        phoneMbInput.setValue(phoneMb);
    }

    @Step("Заполнить поле Кабинет: \"{cabinet}\" ")
    public void enterCabinet(String cabinet) {
        cabinetInput.setValue(cabinet);
    }

    @Step("Выбрать из списка организацию работы: \"{organization}\" ")
    public void enterOrganization(String organization) {
        searchInput.setValue(organization).pressEnter();
        $(byText(organization)).click();
    }

    @Step("Клик на кнопку Сохранить")
    public RegistrationPage clickSaveButton() {
        saveButton.click();
        return this;
    }
    @Step("Проверить ошибку \"Некорректная электронная почта!\"")
    public RegistrationPage checkTheErrorIncorrectEmail() {
        errorIncorrectEmail.shouldHave(text("Некорректная электронная почта!"));
        return this;
    }

    @Step("Проверить отображение информации о пользователе {fio}")
    public RegistrationPage checkInfoUser(String fio) {
        $(byText(fio)).should(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить отображение ошибки \"Не заполнены обязательные поля\"")
    public void checkWhetherTheErrorRequiredFieldsAreNotFilledInIsDisplayed() {
        errorRequiredFieldsAreNotFilledInIsDisplayed.shouldBe(visible);
    }

    @Step("Проверить, что \"логин\" пользователя отображается в профиле пользователя")
    public RegistrationPage checkLoginUserInProfile(String login) {
        $(byText(login)).should(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить, что \"ФИО\" пользователя отображается в профиле пользователя")
    public void checkFioUserInProfile(String fio) {
        $(byText(fio)).should(visible,longTimeout());
    }

    @Step("Проверить, что \"СНИЛС\" пользователя отображается в профиле пользователя")
    public void checkSnilsUserInProfile(String snils) {
        $(byText(snils)).should(visible, defaultTimeout());
    }

    @Step("Проверить, что \"должность\" пользователя отображается в профиле пользователя")
    public void checkJobUserInProfile(String job) {
        $(byText(job)).should(visible, defaultTimeout());
    }

    @Step("Проверить, что \"эл. почта\" пользователя отображается в профиле пользователя")
    public void checkEmailUserInProfile(String mail) {
        $(byText(mail)).should(visible, defaultTimeout());
    }

    @Step("Проверить, что \"телефон\" пользователя отображается в профиле пользователя")
    public void checkPhoneUserInProfile(String phone) {
        $(byText(phone)).should(visible, defaultTimeout());
    }

    @Step("Проверить, что \"организация\" пользователя отображается в профиле пользователя")
    public void checkOrganizationUserInProfile(String organization) {
        $(byText(organization)).should(visible, defaultTimeout());
    }

    @Step("Проверить сообщение: {error}")
    public void checkErrorMessage(String error) {
        regErrorMessage.shouldHave(text(error), defaultTimeout());
    }

}
