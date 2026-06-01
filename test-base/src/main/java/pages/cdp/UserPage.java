package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.FieldTypeInformationObjects;
import io.qameta.allure.Step;
import models.cdp.profileUser.ProfileData;
import models.cdp.profileUser.UserAttributes;

import java.util.concurrent.ThreadLocalRandom;

import static com.codeborne.selenide.CollectionCondition.*;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebSecureUrl;
import static data.enums.FieldTypeInformationObjects.*;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.CustomAssertionsUi.verifyTextExists;
import static utils.TimeoutProviderForDifferentEnvironments.*;


public class UserPage {

    private final SelenideElement
            searchUser = $(byName("candidateSearchValue")),
            userLogin = $(".description"),
            checkUserSearchField = $(".search-form"),
            searchUserButton = $(".btn-md"),
            editProfileUser = $("button[class='btn btn-primary']"),
            searchInputOrganization = $(byName("search")),
            editCardUser = $(".form-horizontal"),
            saveButtonProfile = $(".has-spinner"),
            checkOrganization = $$(".dl-horizontal > dd").get(4),
            generatePasswordButton = $("i[class*='fa-key']"),
            generatePasswordPopupHasOpened = $(".m-b-xs"),
            lettersInThePasswordField = $(byName("one")),
            savePasswordButton = $x("//button[contains(text(),'Сохранить пароль')]"),
            errorPasswordDoesNotMatchTheRules = $("div[aria-label='пароль не соответствует правилам']"),
            profileChangeHistoryButton = $(byText("История изменений профиля")),
            errorTheTableHasMissingValues = $(byText("В таблице отсутствуют значения")),
            profileChangeHistory = $$(".nav-tabs > li").get(2),
            exit = $(".fa.fa-sign-out"),
            searchInput = $(byName("search")),
            registryDownloadPage = $(".pull-left"),
            createButton = $(".fa-plus.m-r-sm"),
            creatingABusinessProcessPopup = $(".modal-content"),
            clickAutotest = $(byText("АВТОТЕСТ")),
            clickPodsystem = $(byText("AUTOTEST")),
            documentTypeValue = $(".ng-option-marked"),
            saveButton = $(byText("Сохранить")),
            businessProcessHasBeenCreated = $(byText("Автотест")),
            editingABusinessProcessPopupHasOpened = $(".modal-title"),
            businessProcessHasBeenDeleted = $(byText("Апрув")),
            deleteButton = $(".fa-trash.m-r-sm"),
            registryOfInformationObjects = $(byText("Реестр информационных объектов")),
            createButtons = $(".fa-plus"),
            popupAddingAnInformationObject = $(".modal-title"),
            checkboxUseAGraphicEditor = $("#checkbox_edit_useVisualEditor"),
            errorMessage = $x("//div[@id='toast-container']"),
            nameGrantingAccessRightsByRequestByName = $("[name='common']"),
            theFindButton = $("button[class='btn btn-primary']"),
            theGrantingAccessRightsByRequestIsDisplayed = $(byText("sysaccess_GrantAccessRightsOnRequest")),
            resultTable = $(".search-result-table"),
            advancedSearch = $(".catalog-registers-filter"),
            advancedSearchButton = $("button[title='Pасширенный поиск']");

    private final ElementsCollection
            userListTable = $$(".table-hover > tbody > tr"),
            userInfoProfile = $$(".description dd"),
            incorrectDateInTheDateField = $$("input.form-control"),
            processCodeField = $$(".form-control.ng-untouched.ng-pristine.ng-valid.ng-star-inserted"),
            processCodeFields = $$x("//input[@type='text']"),
            systemField = $$(".ng-arrow-wrapper"),
            editInformationButton = $$(".fa-info.mouse-pointer"),
            fillFieldsCreatingInformationObject = $$(".modal-content input");


    @Step("Проверить загрузку страницы Пользователи")
    public UserPage checkLoadUserPage() {
        checkUserSearchField.shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Выполнить поиск пользователя с именем {login}")
    public UserPage searchUser(String login) {
        searchUser.val(login).shouldBe(visible, uiTimeout()).pressEnter();
        return this;
    }

    @Step("Нажать кнопку поиска пользователя")
    public UserPage buttonSearchUser() {
        searchUserButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить загрузку списка пользователей")
    public UserPage checkLoadUserList() {
        userListTable.shouldHave(sizeGreaterThanOrEqual(1), longTimeout());
        attachScreenshot("Список пользователей");
        return this;
    }

    @Step("Перейти в карточку пользователя с именем {username}")
    public UserPage goToCardUser(String username) {
        $(format("a[href*='%s']", username)).click();
        return this;
    }

    @Step("Проверить загрузку карточки пользователя {username}")
    public UserPage checkLoadCardUser(String username) {
        $(byText(username)).shouldBe(visible, longTimeout());
        return this;
    }

    @Step("Нажать на кнопку Редактировать сведения")
    public UserPage buttonEditProfileUser() {
        editProfileUser.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить загрузку страницы Редактирование пользователя")
    public UserPage checkLoadEditUser() {
        editCardUser.shouldBe(visible, longestTimeout());
        return this;
    }

    @Step("Выбрать организацию {organization} из списка организаций")
    public UserPage setOrganization(String organization) {
        sleep(8000);
        searchInputOrganization.setValue(organization).pressEnter();
        sleep(8000);
        $(".iCheck-helper").click();
        //$(byName("job")).click();
        //$(".iCheck-helper").click();
        return this;
    }

    @Step("Выбрать организацию работы: \"{organization}\" ")
    public UserPage setOrganization1(String organization) {
        sleep(8000);
        searchInput.setValue(organization).pressEnter();
        sleep(8000);
        //    $(byText(organization)).doubleClick();
        $(".iCheck-helper").click();
        //saveButtonProfile.click();
        return this;
    }

    @Step("Нажать на кнопку сохранить")
    public UserPage saveProfileUser() {
        saveButtonProfile.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить сохранение новой организации в карточке пользователя")
    public UserPage checkOrganization(String organization) {
        checkOrganization.shouldHave(text(organization), longTimeout());
        return this;
    }

    @Step("Открыть карточку блокируемого пользователя")
    public void goToUserCard() {
        $(byText("Тестовая учетная запись для блокировки и разблокировки")).click();
    }

    @Step("Снять группу доступа с пользователя")
    public UserPage removeGroupUser() {
        $(byText("DEMO_VIEW")).should(visible, defaultTimeout()).click();
        $x("//button[contains(text(),'Сохранить изменения')]").click();
        return this;
    }

    @Step("Проверить, что группы доступа сняты с пользователя")
    public UserPage checkRemoveGroupUser() {
        $$("tree-view tree-node").shouldHave(size(0));
        return this;
    }

    @Step("Назначить группу доступа \"DEMO_VIEW\" пользователю")
    public UserPage addGroupUser() {
        $x("//button[contains(text(),'Все группы')]").should(enabled, defaultTimeout()).click();
        $(byText("DEMO_VIEW")).should(visible, defaultTimeout()).click();
        $x("//button[contains(text(),'Сохранить изменения')]").click();
        return this;
    }

    @Step("Проверить, что группа доступа \"DEMO_VIEW\" назначена пользователю")
    public void checkAddGroupUser() {
        $(byText("Просмотр demo документов")).should(visible, defaultTimeout());
    }

    @Step("Перейти на вкладку \"История изменений профиля\" ")
    public void goToProFileChangeHistory() {
        profileChangeHistory.click();
    }


    public UserPage blockUser() {
        step("Заблокировать учетную запись", () -> {
            $("button[title='Заблокировать учетную запись']").should(enabled, longTimeout()).click();
            $("modal-container .ng-arrow-wrapper").should(visible, longTimeout()).click();
            $(byText("Неподтвержденная учетная запись")).should(visible, longTimeout()).click();
            $$(".modal-footer").get(0).$(byText("Сохранить")).should(enabled, longTimeout()).click();
        });
        return this;
    }

    public void checkBlockUser(String messageBlockUser) {
        step("Проверить, что учетная запись пользователя заблокирована", () -> {
            $("button[title='Разблокировать учетную запись']").should(visible, longTimeout());
            $(byText(messageBlockUser)).should(visible, longTimeout());
        });
    }

    @Step("Проверить что пользователь заблокирован")
    public void checkMessageBlockUser() {
        $("button[title='Разблокировать учетную запись']").should(visible, defaultTimeout());
        $(".fa.fa-sign-out").should(visible).click();
    }

    @Step("Назначить права пользователю")
    public void userGroup() {
        $(byName("search")).val("APGR_GENPLAN").should(exist).pressEnter();
        $(byName("job")).click();
    }


    @Step("Проверить назначение прав")
    public void checkAssignGroup() {
        $(".i-checks ng-star-inserted").shouldHave(text("АПГР - НИиПИ Генплана Москвы ГУП")).should(visible);
    }

    @Step("Разблокировать пользователя")
    public void unlockUser() {
        $("button[title='Разблокировать учетную запись']").should(visible, defaultTimeout()).click();
    }

    // Открытие случайной карточки пользователя
    @Step("Открыть любую карточку пользователя")
    public UserPage goToRandomUserCard() {
        ensureUserListIsNotEmpty();

        int randomIndex = ThreadLocalRandom.current().nextInt(userListTable.size());
        SelenideElement randomCard = findRandomCard(userListTable, randomIndex);
        String userName = getUserName(randomCard);
        String linkName = getCardLink(randomCard);
        randomCard.click();
        assert linkName != null;
        addAttachment("Ссылка на карточку пользователя " + userName, linkName);

        return this;
    }

    private String getUserName(SelenideElement card) {
        return card.text();
    }

    private String getCardLink(SelenideElement card) {
        return card.getAttribute("href");
    }

    private void ensureUserListIsNotEmpty() {
        userListTable.shouldHave(sizeGreaterThan(0).because("Список пользователей должен содержать хотя-бы одного пользователя"));
    }


    private static SelenideElement findRandomCard(ElementsCollection userListTable, int randomIndex) {
        return userListTable.get(randomIndex).$$("td").get(1).$("a");
    }

    @Step("Проверить открытие карточки пользователя")
    public void checkCardUser() {
        userLogin.shouldHave(text("Логин")).should(visible);
        attachScreenshot("Карточка пользователя");
    }

    public static void verifyAccountName(UserAttributes userAttributes, String expectedUserLogin) {
        step("Проверить, что актуальный логин пользователя соответствует ожидаемому " + expectedUserLogin, () -> {
            String actualUserLogin = userAttributes.getAccountName();
            assertThat(actualUserLogin).as("Ожидаемый  логин пользователя - %s, фактический - %s", expectedUserLogin, actualUserLogin).isEqualTo(expectedUserLogin);
        });
    }

    public void checkUserProfileData(ProfileData profileData) {
        ElementsCollection profileElements = userInfoProfile;
        if (profileElements.size() >= 2) {
            ProfileData actual = new ProfileData().setLogin(profileElements.get(0).getText()).setFio(profileElements.get(1).getText());
            assertThat(actual.getLogin()).isEqualTo(profileData.getLogin());
            assertThat(actual.getFio()).isEqualTo(profileData.getFio());

        }
    }

    public static void checkBlockAccountUser(UserAttributes actualLockCode, Boolean expectedLockCode) {
        step("Проверить, что тело ответа содержит ожидаемый код блокировки аккаунта " + expectedLockCode, () -> {
            Boolean actualLockCodeValue = (actualLockCode != null) ? actualLockCode.isLock() : null;
            assertThat(actualLockCodeValue).as("Ожидаемый код блокировки аккаунта - %s, фактический - %s", expectedLockCode, actualLockCodeValue).isEqualTo(expectedLockCode);

        });
    }

    public static void checkAccountState(UserAttributes actualAccountInfo, Boolean expectedState) {
        step("Проверить, что аккаунт в ожидаемом состоянии " + (expectedState ? "заблокирован" : "разблокирован"), () -> {
            Boolean actualState = (actualAccountInfo != null) ? actualAccountInfo.isLock() : null;
            assertThat(actualState).as("Ожидаемое состояние аккаунта - %s, фактическое состояние - %s", expectedState, actualState).isEqualTo(expectedState);
        });
    }

    public static void checkMessageBlockAccountUser(UserAttributes actualLockDescription, String expectedLockDescription) {
        step("Проверить, что тело ответа содержит ожидаемую причину блокировки аккаунта " + expectedLockDescription, () -> {
            String actualLockDescriptionValue = (actualLockDescription != null) ? actualLockDescription.getLockDescription() : null;
            assertThat(actualLockDescriptionValue).as("Ожидаемый код блокировки аккаунта - %s, фактический - %s", expectedLockDescription, actualLockDescriptionValue).isEqualTo(expectedLockDescription);
        });
    }

    @Step("Нажать на кнопку \"Сгенерировать пароль\"")
    public UserPage clickOnTheGeneratePasswordButton() {
        generatePasswordButton.shouldBe(visible, longestTimeout()).click();
        return this;
    }

    @Step("Проверить, что открылся попап \"Сгенерировать пароль\"")
    public UserPage checkThatTheGeneratePasswordPopupHasOpened() {
        generatePasswordPopupHasOpened.should(visible, longestTimeout());
        return this;
    }

    @Step("Ввести в поле пароль русские и латинские буквы")
    public UserPage enterRussianAndLatinLettersInThePasswordField() {
        lettersInThePasswordField.setValue("QwertyЦуке1").shouldBe(visible, longTimeout());
        return this;
    }

    @Step("Нажать кнопку \"Сохранить пароль\"")
    public UserPage clickTheSavePasswordButton() {
        savePasswordButton.should(visible, longestTimeout()).click();
        return this;
    }

    @Step("Проверить ошибку \"пароль не соответствует правилам\"")
    public void checkTheErrorPasswordDoesNotMatchTheRules() {
        errorPasswordDoesNotMatchTheRules.shouldBe(visible, longestTimeout());
    }

    @Step("Нажать на кнопку \"История изменения профиля\"")
    public UserPage clickOnTheProfileChangeHistoryButton() {
        profileChangeHistoryButton.click();
        return this;
    }

    @Step("Ввести в поле дата некорректную дату")
    public UserPage enterAnIncorrectDateInTheDateField() {
        incorrectDateInTheDateField.get(2).setValue("3.04.2024").pressEnter();
        return this;
    }

    @Step("Проверить ошибку \"В таблице отсутствуют значения\"")
    public UserPage checkTheErrorTheTableHasMissingValues() {
        errorTheTableHasMissingValues.shouldBe(visible);
        return this;
    }

    @Step("Ввести в поле пароль  латинские буквы")
    public UserPage enterLatinLettersInThePasswordField() {
        lettersInThePasswordField.setValue("qwertyTyIup").should(visible, longTimeout());
        return this;
    }

    @Step("Ввести в поле пароль меньше 9 букв")
    public UserPage enter9LettersInThePasswordField() {
        lettersInThePasswordField.setValue("Qwerty12").shouldBe(visible, uiTimeout());
        return this;
    }

    @Step("Ввести пароль из прописных букв")
    public UserPage enterAPasswordInUppercaseLetters() {
        lettersInThePasswordField.setValue("QWERTY1234").shouldBe(visible, longestTimeout());
        return this;
    }

    @Step("Ввести пароль из строчных букв")
    public UserPage enterAPasswordInLowercaseLetters() {
        lettersInThePasswordField.setValue("qwerty1234").shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить, что cлучайный пароль сохранился")
    public UserPage checkThaThePasswordHasBeenSaved(String newPassword) {
        lettersInThePasswordField.setValue(newPassword);
        savePasswordButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить случайный пароль при авторизации")
    public void checkRandomPasswordDuringLogin(String newPassword) {
        open(getWebSecureUrl());
        $(".title_login").shouldBe(visible, longTimeout()).click();
        $("#username").setValue("test_generate").shouldBe(visible, longTimeout());
        $("#password").setValue(newPassword).shouldBe(visible, longTimeout());
    }

    @Step("Нажать выйти в приложении")
    public UserPage clickExitInTheApplication() {
        $("#sidebar_system-name").should(enabled).shouldBe(visible, longestTimeout()).click();
        exit.should(enabled).shouldBe(visible, longestTimeout()).click();
        return this;
    }

    @Step("Проверить страницу загрузки реестра 'Реестр конфигураций бизнес-процессов' ")
    public UserPage checkTheRegistryDownloadPage() {
        sleep(20000);
        registryDownloadPage.shouldBe(visible)
                .shouldHave(text("Реестр конфигураций бизнес-процессов"));
        return this;
    }

    @Step("Нажать кнопку 'Создать' ")
    public UserPage clickTheCreateButton() {
        createButton.shouldHave(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить открытие попапа 'Создание бизнес-процесса' ")
    public UserPage checkTheOpeningOfTheCreatingABusinessProcessPopup() {
        creatingABusinessProcessPopup.should(visible);
        return this;
    }

    @Step("Ввести значение в поле 'Код процесса' ")
    public UserPage enterAValueInTheProcessCodeField(String code) {
        processCodeFields.get(0).setValue(code).pressEnter();
        return this;
    }

    @Step("Ввести значение в поле 'Наименование процесса' ")
    public UserPage enterValueInTheProcessNameField(String nameProcess) {
        processCodeFields.get(1).setValue(nameProcess);
        return this;
    }


    @Step("Ввести значение в поле 'Система' ")
    public UserPage enterAValueInTheSystemField() {
        sleep(2000);
        systemField.get(0).click();
        clickAutotest.click();
        return this;
    }

    @Step("Проверить ввод значения в поле 'Система' ")
    public UserPage checkEntryInSystemField(String code) {
        systemField.get(0).shouldHave(text(code));
        return this;
    }

    @Step("Ввести значение в поле 'Подсистема' ")
    public UserPage enterAValueInTheSubsystemField() {
        systemField.get(1).click();
        clickPodsystem.click();
        return this;
    }

    @Step("Ввести значение в поле 'Тип документа' ")
    public UserPage enterAValueInTheDocumentTypeField() {
        systemField.get(2).click();
        documentTypeValue.click();
        return this;
    }

    @Step("Нажать кнопку 'Сохранить' ")
    public UserPage clickTheSaveButton() {
        saveButton.click();
        return this;
    }

    @Step("Проверить загрузку таблицы с конфигурациями бизнес-процессов")
    public UserPage checkLoadTableBusinessProcess() {
        resultTable.shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить, что 'Код процесса' {processCode}, 'Наименование процесса' {processName}, 'Система' {system}, " +
            "'Подсистема' {podSystem}, 'Тип документа' {typeDocument} присутствует в результатах поиска")
    public UserPage checkProcessDetailsInTable(
            String processCode,
            String processName,
            String system,
            String podSystem,
            String typeDocument) {
        resultTable.shouldHave(
                text(processCode),
                text(processName),
                text(system),
                text(podSystem),
                text(typeDocument)
        ).shouldBe(visible, defaultTimeout()); // отдельно проверяем видимость с таймаутом
        return this;
    }

    @Step("Проверить, что бизнес-процесс создан")
    public UserPage checkThatTheBusinessProcessHasBeenCreated() {
        sleep(45000);
        businessProcessHasBeenCreated.should(visible);
        return this;
    }

    @Step("Нажать кнопку 'Редактировать сведения' ")
    public UserPage clickTheEditInformationButton() {
        editInformationButton.get(0).click();
        return this;
    }

    @Step("Проверить, что попап \"Редактирование бизнес-процесса\" открылся")
    public UserPage checkThatTheEditingABusinessProcessPopupHasOpened() {
        editingABusinessProcessPopupHasOpened.shouldHave(text("Редактирование бизнес-процесса"));
        return this;
    }

    @Step("Нажать кнопку \"Удалить\"")
    public void clickTheDeleteButton() {
        deleteButton.click();
    }

    @Step("Проверить, что бизнес-процесс удалился")
    public void checkThatTheBusinessProcessHasBeenDeleted() {
        businessProcessHasBeenDeleted.shouldNotBe(visible);
    }

    @Step("Проверить страницу загрузки реестра \"Реестр информационных объектов\"")
    public UserPage checkTheRegistryDownloadPageRegistryOfInformationObjects() {
        registryOfInformationObjects.should(visible);
        return this;
    }

    @Step("Нажать кнопку \"Создать\"")
    public UserPage clickTheCreateButtons() {
        createButtons.click();
        return this;
    }

    // Проверить наличие поля с указанным индексом
    private void checkFieldExists(int index) {
        if (index < 0 || index >= fillFieldsCreatingInformationObject.size()) {
            throw new IllegalArgumentException("Поле с индексом " + index + " не существует.");
        }
    }

    @Step("Ввести значение в поле {fieldType.description}")
    public UserPage enterValueInField(FieldTypeInformationObjects fieldType, String value) {
        checkFieldExists(fieldType.getIndex());
        fillFieldsCreatingInformationObject.get(fieldType.getIndex()).val(value).pressEnter();
        return this;
    }

    @Step("Ввести значение в поле \"Код модели ИО\" ")
    public UserPage enterValueInTheIOModelCodeField(String modelCode) {
        return enterValueInField(IO_MODEL_CODE, modelCode);
    }

    @Step("Ввести значение в поле \"Наименование модели ИО\" ")
    public UserPage enterValueInTheIOModelNameField(String modelName) {
        return enterValueInField(IO_MODEL_NAME, modelName);
    }

    @Step("Ввести значение в поле \"Тип ИО\"")
    public UserPage enterValueInTheIoTypeField(String typeIo) {
        return enterValueInField(IO_TYPE, typeIo);
    }

    @Step("Ввести значение в поле \"Система\"")
    public UserPage enterValueInTheSystemFields(String systemModel) {
        return enterValueInField(SYSTEM, systemModel);
    }

    @Step("Ввести значение в поле \"Подсистема\"")
    public UserPage enterValueInTheSubsystemFields(String subsystem) {
        return enterValueInField(SUBSYSTEM, subsystem);
    }

    @Step("Ввести значение в поле \"Типы документов\"")
    public UserPage enterValueInTheDocumentTypeField(String documentType) {
        return enterValueInField(DOCUMENT_TYPE, documentType);
    }

    @Step("Ввести значение в поле \"Путь к репозиторию в GIT\"")
    public UserPage enterValueInTheGITRepositoryPathField(String gitPath) {
        return enterValueInField(GIT_PATH, gitPath);
    }

    @Step("Ввести значение в поле \"Путь к файлу\"")
    public UserPage enterValueInTheFilePathField(String filePath) {
        return enterValueInField(FILE_PATH, filePath);
    }

    @Step("Ввести значение в поле \"Глобальный путь\"")
    public UserPage enterValueInTheGlobalPathField(String globalPath) {
        return enterValueInField(GLOBAL_PATH, globalPath);
    }

    @Step("Нажать на чек-бокс \"Использовать графический редактор\"")
    public UserPage clickOnTheCheckboxUseAGraphicEditor() {
        checkboxUseAGraphicEditor.click();
        return this;
    }

    @Step("Проверить сообщение об ошибке \"Код процесса не соответствует правилам\"")
    public void checkTheErrorMessageProcessCodeDoesNotMatchTheRules() {
        errorMessage.should(visible).should(text("Код процесса не соответствует правилам"));
    }

    @Step("Проверить открытие попапа \"Добавление информационного объекта\"")
    public UserPage checkOpeningOfThePopupAddingAnInformationObject() {
        popupAddingAnInformationObject.shouldHave(text("Добавление информационного объекта"));
        return this;
    }

    @Step("Проверить сообщение об ошибке \"Не заполнены обязательные поля\"")
    public void checkTheErrorMessageRequiredFieldsAreNotFilledIn() {
        errorMessage.shouldHave(text("Не заполнены обязательные поля"));
    }

    @Step("Проверить, что при отсутствии заполнения обязательных полей объект создается")
    public UserPage checkTheErrorMessageRequiredFields() {
        errorMessage.shouldNotBe(visible);
        return this;
    }

    @Step("В поле поиск ввести наименование \"Предоставление прав доступа по заявке» по наименованию\"")
    public UserPage inTheSearchFieldEnterTheNameGrantingAccessRightsByRequestByName() {
        nameGrantingAccessRightsByRequestByName.setValue("Предоставление прав доступа по заявке");
        return this;
    }

    @Step("Нажать на кнопку \"Найти\"")
    public UserPage clickOnTheFindButton() {
        theFindButton.click();
        return this;
    }

    @Step("Проверить, что \"Предоставление прав доступа по заявке»\" отображается в списке")
    public void checkTheGrantingAccessRightsByRequestIsDisplayed() {
        verifyTextExists("sysaccess_GrantAccessRightsOnRequest");
    }

    @Step("Нажать на кнопку \"Расширенный поиск\"")
    public UserPage clickOnTheAdvancedSearchButton() {
        advancedSearchButton.click();
        return this;
    }

    @Step("Проверить доступность полей 'Расширенного поиска' ")
    public UserPage checkLoadAdvancedSearch() {
        advancedSearch.should(visible);
        return this;
    }
}
