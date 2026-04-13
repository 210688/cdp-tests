package ru.mos.smart.cdp.ui;

import data.enums.HeaderTableInRegisters;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import models.cdp.profileUser.UserData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static data.enums.HeaderTableInRegisters.*;
import static data.enums.Sidebar.*;
import static utils.DataUtils.*;

@Epic("OASI")
@Feature("CDP")
@Story("USERPROFILE")
@Layer("ui")
public class UserProfileTest extends CdpTestBase {
    private final UserData userData = new UserData();

    private final String login = userData.getLoginUi();
    private final String displayName = userData.getDisplayName();
    private final String job = userData.getJob();
    private final String snils = userData.getSnils();
    private final String mail$ = userData.getMail$();
    private final String telephone = userData.getTelephone();
    private final String processCode = generateRandomProcessCode(LOCALE_EN);
    private final String processCodes = generateRandomProcessCodes(LOCALE_EN);

    @Test
    @AllureId("20340")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(57)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("ldap"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Открыть карточку пользователя")
    @Description("Проверить открытие карточки пользователя через интерфейс поиска пользователей, "
            + "в карточке отображаются группы пользователя и личная карточка пользователя")
    void checkSearchUser() {
        HeaderTableInRegisters[] expectedHeaderTableInRegisters = {NUMBER_BTI, OKRUG, RAION, STREET, DOM, KORPUS};
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser("prava_test_user")
                .checkLoadUserList()
                .goToCardUser("prava_test_user");

    }

    @Test
    @AllureId("19946")
    @Comment(description = "Посмотреть в сторону апи, не стабильный тест")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(58)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("ldap"), @Tag("userprofile"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    @OnPreprodAndStageAndLcsOnly
    @DisplayName("Переместить пользователя в другую организацию через редактирование")
    @Description("Проверить, что происходит осуществление перевода пользователя в другую организацию, " +
            "новая организация отображается в карточке пользователя")
    void checkOrganizationModificationInUserCard() {
        String userName = "prava_test_user";
        String organization = "что-то новое";
        String organizationKrlb = "Кронверк Лаб";
        String krlb = "Пользователи/Организация/Кронверк Лаб (KL) ";
        String koroleva = "Пользователи/Организация/что-то новое ";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .buttonEditProfileUser()
                .checkLoadEditUser()
                .setOrganization1(organization)
                .saveProfileUser()
                .checkOrganization(koroleva)
                .buttonEditProfileUser()
                .checkLoadEditUser()
                .setOrganization(organizationKrlb)
                .saveProfileUser()
                .checkOrganization(krlb);
    }

    @Test
    @AllureId("21549")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(59)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("ldap"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Сохранить пароль не соответствующего условию \"Наличие только латинских и русских букв\"")
    @Description("Проверить, что не сохраняется пароль не соответствующего условию \"пароль не соответствует правилам\"")
    void savePasswordHavingOnlyLatinLetters() {
        String userName = "prava_test_user";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened()
                .enterRussianAndLatinLettersInThePasswordField()
                .clickTheSavePasswordButton()
                .checkTheErrorPasswordDoesNotMatchTheRules();
    }

    @Test
    @AllureId("21550")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(60)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("ldap"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Сохранить пароль не соответствующего условию \"Наличие только латинских букв\"")
    @Description("Проверить, что не сохраняется пароль не соответствующего условию \"наличие только латинских букв\"")
    void savePasswordWithLatinLetters() {
        String userName = "prava_test_user";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened()
                .enterLatinLettersInThePasswordField()
                .clickTheSavePasswordButton()
                .checkTheErrorPasswordDoesNotMatchTheRules();
    }

    @Test
    @AllureId("21551")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(61)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("ldap"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Сохранить пароль  не соответствующего условию \"Число символов от 9 до 15\"")
    @Description("Проверить, что не сохраняется пароль не соответствующего условию \"Число символов от 9 до 15\"")
    void savingAPasswordWithNumberOfCharactersFrom9To15() {
        String userName = "prava_test_user";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened()
                .enter9LettersInThePasswordField()
                .clickTheSavePasswordButton()
                .checkTheErrorPasswordDoesNotMatchTheRules();
    }

    @Test
    @AllureId("20166")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(62)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("ldap"), @Tag("userprofile"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Сгенерировать новый пароль пользователю")
    @Description("Проверить, что назначается новый пароль пользователю и пользователь успешно под ним регистрируется")
    void generateUserPassword() {
        String newPassword = generateRandomPositivePassword(LOCALE_EN);
        sidebarPage.clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage.checkLoadUserPage()
                .searchUser("test_generate")
                .checkLoadUserList()
                .goToCardUser("test_generate")
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened().
                checkThaThePasswordHasBeenSaved(newPassword).
                clickExitInTheApplication().
                checkRandomPasswordDuringLogin(newPassword);
    }

    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1437"})
    @Comment(description = "На проде нельзя создавать бп")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("21518")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(63)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("platform"), @Tag("positive"), @Tag("userprofile"), @Tag("cdp"), @Tag("onlyStageAndPreprod"), @Tag("defect")})
    @DisplayName("Создать бизнес-процесс с наименованием \"Автотест\"")
    @Description("Проверить, что бизнес-процесс с наименованием \"Автотест\" успешно создается и доступен к просмотру")
    void createABusinessProcess() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, BUSINESS_PROCESS_CONFIGURATION);
        userPage
                .checkTheRegistryDownloadPage()
                .clickTheCreateButton()
                .checkTheOpeningOfTheCreatingABusinessProcessPopup()
                .enterAValueInTheProcessCodeField(processCode)
                .enterValueInTheProcessNameField("Автотест")
                .enterAValueInTheSystemField()
                .enterAValueInTheSubsystemField()
                .enterAValueInTheDocumentTypeField()
                .clickTheSaveButton()
                .checkLoadTableBusinessProcess()
                .clickOnTheAdvancedSearchButton()
                .checkLoadAdvancedSearch()
                .checkLoadTableBusinessProcess()
                .enterAValueInTheProcessCodeField(processCode)
                .checkProcessDetailsInTable(processCode, "Автотест", "АВТОТЕСТ",
                        "АВТОТЕСТ", "Тип документа для AUTOTEST")
                .clickTheEditInformationButton()
                .checkThatTheEditingABusinessProcessPopupHasOpened()
                .clickTheDeleteButton();

    }
    //TODO добавить проверки на 5 элементов после создания

    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1441"})
    @AllureId("21513")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(64)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("userprofile"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Создать реестр информационных объектов при отсутствии обязательных полей")
    @Description("Проверить создание реестра информационных объектов, без одного обязательного поля")
    void createARegisterOfInformationObjectsInTheAbsenceOfMandatoryFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REGISTRY_OF_INFORMATION_OBJECTS);
        userPage
                .checkTheRegistryDownloadPageRegistryOfInformationObjects()
                .clickTheCreateButtons()
                .checkOpeningOfThePopupAddingAnInformationObject()
                .enterValueInTheIOModelCodeField("Тестовая модель")
                .enterValueInTheIOModelNameField("Тестовая")
                .enterValueInTheSystemFields("DEMO")
                .enterValueInTheSubsystemFields("Демо для конструктора")
                .enterValueInTheDocumentTypeField("Тестовые документы")
                .enterValueInTheGITRepositoryPathField("/")
                .clickTheSaveButton()
                .checkTheErrorMessageRequiredFieldsAreNotFilledIn();

    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1442",
            "https://itpm.mos.ru/browse/CDP-1443",
    })
    @AllureId("21512")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(65)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("userprofile"), @Tag("onlyStageAndPreprod"), @Tag("defect")})
    @DisplayName("Создать реестр информационных объектов")
    @Description("Проверить, что реестр информационных объектов создаётся")
    void createARegistryOfInformationObjects() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REGISTRY_OF_INFORMATION_OBJECTS);
        userPage
                .checkTheRegistryDownloadPageRegistryOfInformationObjects()
                .clickTheCreateButtons()
                .checkOpeningOfThePopupAddingAnInformationObject()
                .enterValueInTheIOModelCodeField("Тестовая модель")
                .enterValueInTheIOModelNameField("Тестовая")
                .enterValueInTheIoTypeField("Общеплатформенный")
                .enterValueInTheSystemFields("DEMO")
                .enterValueInTheSubsystemFields("Демо для конструктора")
                .enterValueInTheDocumentTypeField("Тестовые документы")
                .enterValueInTheGITRepositoryPathField("/")
                .enterValueInTheFilePathField("/")
                .enterValueInTheGlobalPathField("/")
                .clickOnTheCheckboxUseAGraphicEditor()
                .clickTheSaveButton();
    }

    @Test
    @AllureId("21517")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(66)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("userprofile"), @Tag("platform")})
    @DisplayName("Шаблон код процесса при создании бизнес-процесса")
    @Description("Проверить ошибку при заполнении кода процесса при создании бизнес-процесса не по шаблону")
    void processCodeTemplateWhenCreatingABusinessProcess() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, BUSINESS_PROCESS_CONFIGURATION);
        userPage
                .checkTheRegistryDownloadPage()
                .clickTheCreateButton()
                .checkTheOpeningOfTheCreatingABusinessProcessPopup()
                .enterAValueInTheProcessCodeField(processCodes)
                .enterValueInTheProcessNameField("Автотест")
                .enterAValueInTheSystemField()
                .enterAValueInTheSubsystemField()
                .enterAValueInTheDocumentTypeField()
                .clickTheSaveButton()
                .checkTheErrorMessageProcessCodeDoesNotMatchTheRules();

    }

    @Test
    @Comment(description = "Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("21521")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(67)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("negative"), @Tag("userprofile"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Отображение сообщения \"Некорректная электронная почта!\" в заявке на регистрацию пользователя")
    @Description("Проверить сообщение \"Некорректная электронная почта!\" при вводе почты cпец. символов")
    void displayingInvalidEmailMessageInUserRegistrationApplication() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        String organization = "Кронверк Лаб";
        registrationPage
                .setRequiredFields(login, displayName, snils, job, mail$, telephone, organization)
                .clickSaveButton()
                .checkTheErrorIncorrectEmail();
    }

    @Test
    @AllureId("21548")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(68)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("userprofile"), @Tag("platform")})
    @DisplayName("Сохранить пароль не соответствующего условию \"Наличие прописных букв\"")
    @Description("Проверить, что не сохраняется пароль не соответствующего условию \"Наличие прописных букв\"")
    void savePasswordThatDoesNotMeetThePresenceOfUppercaseLettersCondition() {
        String userName = "prava_test_user";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened()
                .enterAPasswordInUppercaseLetters()
                .clickTheSavePasswordButton()
                .checkTheErrorPasswordDoesNotMatchTheRules();
    }

    @Test
    @AllureId("21547")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(69)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("negative"), @Tag("userprofile"), @Tag("platform")})
    @DisplayName("Сохранить пароль не соответствующего условию \"Наличие строчных букв\"")
    @Description("Проверить, что не сохраняется пароль не соответствующего условию \"Наличие прописных букв\"")
    void savePasswordThatDoesNotMeetTheLowercaseLettersCondition() {
        String userName = "prava_test_user";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(userName)
                .buttonSearchUser()
                .checkLoadUserList()
                .goToCardUser(userName)
                .checkLoadCardUser(userName)
                .clickOnTheGeneratePasswordButton()
                .checkThatTheGeneratePasswordPopupHasOpened()
                .enterAPasswordInLowercaseLetters()
                .clickTheSavePasswordButton()
                .checkTheErrorPasswordDoesNotMatchTheRules();
    }

    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1473"})
    @Comment(description = "Поиск не работает")
    @AllureId("20195")
    @Owner("Kozlov")
    @Layer("ui")
    @UserParameter(70)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("userprofile"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Открыть схему бизнес-процесса \"Предоставление прав доступа по заявке\"")
    @Description("Проверить, что открывается схема бизнес-процесса \"Предоставление прав доступа по заявке\"")
    void openTheBusinessProcessDiagramProvidingAccessRightsUponRequest() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, BUSINESS_PROCESS_CONFIGURATION);
        userPage
                .checkTheRegistryDownloadPage()
                .inTheSearchFieldEnterTheNameGrantingAccessRightsByRequestByName()
                .clickOnTheFindButton()
                .checkTheGrantingAccessRightsByRequestIsDisplayed();
    }


    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1473"})
    @AllureId("20195")
    @Owner("Kozlov")
    @Layer("ui")
    @UserParameter(70)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("userprofile"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Открыть схему бизнес-процесса \"Предоставление прав доступа по заявке\"")
    @Description("Проверить, что открывается схема бизнес-процесса \"Предоставление прав доступа по заявке\"")
    void searchTheBusinessProcessDiagramProvidingAccessRightsUponRequest() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, BUSINESS_PROCESS_CONFIGURATION);
        userPage
                .checkTheRegistryDownloadPage()
                .inTheSearchFieldEnterTheNameGrantingAccessRightsByRequestByName()
                .clickOnTheFindButton()
                .checkTheGrantingAccessRightsByRequestIsDisplayed();
    }
}
