package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import utils.download.FileDownloadManager;
import utils.testBase.Cdp2TestBaseForPages;
import utils.validators.PdfValidator;

import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.CollectionCondition.texts;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.*;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static steps.ConstructorFormSteps.*;
import static utils.TimeoutProviderForDifferentEnvironments.*;

@UseTestFiles
public class MainPage extends Cdp2TestBaseForPages {

    private static final SelenideElement
            welcomeMessage = $(".bs-text-ex"),
            welcomeMessageModalWindow = $("div.modal-content"),
            headerOfWelcomeMessageModalWindow = $("div.modal-content h1.bs-text-ex__h1"),
            textMessageOfWelcomeMessageModalWindow = $("div.modal-content label.bs-text-ex__descr"),
            sudirDataModalWindow = $("div.modal-dynamic-form"),
            fieldIsRequiredNotification = $("div.invalid-feedback"),
            sudirPostLinkDataModalWindow = $("div.modal-dynamic-form h4.bs-text-ex__h4 a"),
            modalWindowCloseButton = $("formly-field.btnClose-modal"),
            welcomeUserMessage = $("formly-field.surname"),
            notificationScreenForFirstEntrance = $("formly-field.FirstLog_text_ex"),
            returnToTrainingButton = $("button.btn-type-basic"),
            updateButton = $("button.btn-type-main"),
            currentDateOnMainPage = $(".align-items-end"),
            systemLinkBlock = $("trv-collection-manager.align-items-center"),
            mainPageCard = $("div.card-page-view__card"),
            notificationButton = $("button.notifications-button"),
            notificationCounter = $("div.icon__notifications"),
            notificationModalWindow = $("div.modal-body"),
            organizationFullNameField = $("a.selector-parameters-item__value"),
            searchOrganizationFullNameList = $("input.selector-parameters__search"),
            chooseOrganizationFullName = $("div[title='ООО \"Кронверк Лаб\"']"),
            uploadFileName = $("div.trv-file-upload__file-name"),
            previewTrainingFileButton = $("span[title='Предварительный просмотр']"),
            loadingIndicator = $("div.loading-indicator"),
            expandButton = $("button[title='Развернуть/свернуть']"),
            pdfViewer = $("pdf-viewer.pdf-viewer"),
            confirmButton = $("button.btn-type-main"),
            seeAllNotificationButton = $(byText("Посмотреть все")),
            markAllButton = $(byText("Отметить все")),
            notification = $("p.no-br"),
            firstNotification = $("div[id='0']"),
            firstNotificationText = $("div[id='0'] p.bs-text-ex__text"),
            continueButton = $("button.btn-danger"),
            notificationDescription = $("p.no-br-sub"),
            headerOfNotificationOfSuccessfulRegistrationCard = $("h1.bs-text-ex__h1"),
            descriptionOfNotificationOfSuccessfulRegistrationCard = $("trv-container.ng-star-inserted div.align-items-start p.bs-text-ex__text"),
            newsAndNotificationHeader = $("h1.bs-text-ex__h1"),
            mainPageFavouriteActionsBlock = $(("formly-field.container_shadows"), 4),
            favInFavouriteActionsBlock = mainPageFavouriteActionsBlock.$(("div.checked"), 3),
            moreNewsButton = $(byText("Больше новостей")),
            editAppButton = $("button[title='Редактировать приложение']"),
            backToMainPageButton = $("a.logo"),
            allNewsTitle = $("h3.bs-text-ex__h3");
    private static final ElementsCollection
            mainPageBlocks = $$("h3.bs-text-ex__h3"),
            notificationList = $$("p.no-br");

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();

    @Step("Вернуться на главную страницу")
    public MainPage backToMainPage() {
        backToMainPageButton.click();
        checkVisibleMessage();
        return this;
    }

    @Step("Проверить приветственное сообщение после успешной авторизации")
    public void checkVisibleMessage() {
        welcomeMessage.shouldHave(text("Добро пожаловать"));
    }

    @Step("Проверить приветственное сообщение после успешной авторизации для тестового пользователя")
    public MainPage checkVisibleMessageForTestUser() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Сороквосемь"), longestTimeout());
        return this;
    }

    @Step("Проверить приветственное сообщение после успешной авторизации для нового пользователя")
    public MainPage checkVisibleMessageForNewTestUser() {
        headerOfWelcomeMessageModalWindow.shouldHave(text(WELCOME_MESSAGE.toString()), uiTimeout());
        textMessageOfWelcomeMessageModalWindow.shouldHave(text(DESCRIPTION_WELCOME_MESSAGE.toString()), uiTimeout());
        return this;
    }

    @Step("Проверить отсутствие приветственного сообщения после авторизации для уже зарегистрированного пользователя")
    public MainPage checkThatHelloMessageNotExistedForAlreadyRegisteredUser() {
        headerOfWelcomeMessageModalWindow.shouldNot(exist);
        textMessageOfWelcomeMessageModalWindow.shouldNot(exist);
        return this;
    }

    @Step("Проверить наличие файла с обучением ЕЦП ГД в приветственном модальном окне")
    public MainPage checkForPresenceTrainingFile() {
        uploadFileName.shouldHave(text(TRAINING_FILE_NAME.toString()));
        return this;
    }

/*
    @Step("Открыть предпросмотр обучающего файла")
    public MainPage openPreviewOfTrainingFile() {
        previewTrainingFileButton.shouldBe(visible).click();
        loadingIndicator.shouldNotBe(visible, uiTimeout());
        expandButton.click();
        sleep(4000);
        assertDoesNotThrow(() -> pdfCompare(pdfViewer,"pdf_training_screenshot"),
        "Ошибка при сравнении скриншотов");
        return this;
    }
*/


    @Step("Скачать обучающий PDF файл")
    public MainPage downloadTheTrainingPDFFile(
            String fileName,
            String fileID,
            int pageCount,
            long maxFileSizeInMB
    ) {
        try {
            FileDownloadManager fileDownloadManager =
                    new FileDownloadManager(Path.of(TEMP_PATH), fileName);

            Response response =
                    getDownloadFileByIdForServiceUser(fileID, 200);

            Path downloadedFile =
                    fileDownloadManager.downloadAndValidate(response, ".pdf");

            PdfValidator pdfValidator = new PdfValidator();

            pdfValidator.checkPdfPageCount(downloadedFile, pageCount);
            pdfValidator.checkPdfFileSize(downloadedFile, maxFileSizeInMB);

            return this;

        } finally {
            clearTempDirectory(TEMP_PATH);
        }
    }

    @Step("Закрыть модальное окно")
    public MainPage closeModalWindow() {
        modalWindowCloseButton.shouldBe(visible, ofSeconds(10)).click();
        welcomeMessageModalWindow.shouldNotBe(visible, ofSeconds(2));
        return this;
    }

    @Step("Проверить приветственное сообщение на главной странице")
    public MainPage checkWelcomeMessageOnMainPage() {
        welcomeUserMessage.shouldHave(text("Добро пожаловать, Сорокпять"), uiTimeout());
        return this;
    }

    @Step("Проверить отображение экранной формы системного оповещения о процессе регистрации")
    public MainPage checkTheDisplayNotificationScreenAboutRegistryProcess() {
        notificationScreenForFirstEntrance.shouldHave(text("Регистрация в системе будет завершена в течение минуты."), ofSeconds(5));
        notificationScreenForFirstEntrance.shouldHave(text("После этого нажмите кнопку \"Обновить\"."), ofSeconds(5));
        return this;
    }

    @Step("Проверить отсутствие экранной формы системного оповещения о процессе регистрации")
    public MainPage checkAbsenceNotificationScreenAboutRegistryProcess() {
        notificationScreenForFirstEntrance.shouldNot(visible);
        return this;
    }

    @Step("Проверить появление модального окна с данными из судир")
    public MainPage checkAppearanceOfModalWindowWithDataFromSudir() {
        sudirDataModalWindow.shouldHave(text(" Подтвердите данные  "), ofSeconds(5));
        sudirDataModalWindow.shouldHave(text("При наличии ошибок в данных обратитесь в поддержку СУДИР по адресу   "));
        sudirDataModalWindow.shouldHave(text("sudir_support@mos.ru  "));
        sudirDataModalWindow.shouldHave(text(" После получения уведомления об обновлении данных потребуется повторная авторизация"));
        sudirPostLinkDataModalWindow.shouldHave(href("mailto:sudir_support@mos.ru"));
        return this;
    }


    @Step("Проверка автоматического заполнения полей в модальном окне данными из судир")
    public MainPage checkAutofillFieldsInUserRegistrationTask() {
        sudirDataModalWindow.shouldHave(text(valuesOfTasksFields.getSurnameOfNewUser()));
        sudirDataModalWindow.shouldHave(text(valuesOfTasksFields.getNameOfNewUser()));
        sudirDataModalWindow.shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser()));
        sudirDataModalWindow.shouldHave(text(valuesOfTasksFields.getEmailOfNewUser()));
        return this;
    }

    @Step("Выбор организации из списка")
    public MainPage chooseOrganizationFromList() {
        organizationFullNameField.click();
        searchOrganizationFullNameList.setValue(valuesOfTasksFields.getOrganizationName()).pressEnter();
        chooseOrganizationFullName.shouldBe(visible).click();
        organizationFullNameField.shouldHave(text(valuesOfTasksFields.getOrganizationFullName()));
        return this;
    }

    @Step("Нажать на кнопку 'Подтвердить'")
    public MainPage clickOnConfirmButton() {
        confirmButton.shouldBe(visible).click();
        return this;
    }

    @Step("Проверить что модальное окно с данными из судир не отображается")
    public MainPage checkThatModalWindowWithDataFromSudirIsNotDisplayed() {
        sudirDataModalWindow.shouldNot(exist);
        return this;
    }

    @Step("Проверить оповещение о необходимости заполнения поля организации")
    public MainPage checkThatNotificationAboutNeedToFillOrganizationField() {
        fieldIsRequiredNotification.shouldBe(visible, ofSeconds(2));
        return this;
    }

    @Step("Нажать на кнопку 'Вернуться к обучению'")
    public MainPage clickOnReturnToTrainingButton() {
        returnToTrainingButton.shouldBe(visible).click();
        return this;
    }

    @Step("Проверить наличие кнопок 'Обновить' и 'Вернуться к обучению' на форме системного оповещения")
    public MainPage checkPresenceOfRefreshAndReturnToTrainingButtonsOnTheSystemNotificationForm() {
        returnToTrainingButton.shouldBe(visible);
        updateButton.shouldBe(visible);
        return this;
    }

    @Step("Проверка появления формы системного оповещения о процессе регистрации")
    public MainPage checkAppearanceOfTheSystemNotificationForm() {
        notificationScreenForFirstEntrance.shouldHave(text("Регистрация в системе будет завершена в течение минуты."));
        return this;
    }

    @Step("Нажать на кнопку 'Обновить' в экранной форме системного оповещения о процессе регистрации до истечения минуты")
    public MainPage clickRefreshButtonBeforeOneMinutePassed() {
        checkTheDisplayNotificationScreenAboutRegistryProcess();
        updateButton.shouldBe(visible).shouldHave(text("Обновить")).click();

        return this;
    }

    @Step("Нажать на кнопку 'Обновить' в экранной форме системного оповещения о процессе регистрации по истечении минуты")
    public MainPage clickRefreshButtonAfterOneMinuteWaiting() {
        boolean isTextPresent = notificationScreenForFirstEntrance
                .has(text("Регистрация в системе будет завершена в течение минуты."));
        if (isTextPresent) {
            try {
                checkTheDisplayNotificationScreenAboutRegistryProcess();
                notificationScreenForFirstEntrance.shouldNotHave(text("Регистрация в системе будет завершена в течение минуты."),
                        ofSeconds(70));
            } catch (AssertionError e) {
                updateButton.shouldBe(visible).shouldHave(text("Обновить")).click();
                sleep(3000);
                boolean isTextStillPresent = notificationScreenForFirstEntrance
                        .has(text("Регистрация в системе будет завершена в течение минуты."));
                if (isTextStillPresent) {
                    try {
                        refresh();
                        sleep(3000);
                        checkTheDisplayNotificationScreenAboutRegistryProcess();
                        notificationScreenForFirstEntrance.shouldNotHave(text("Регистрация в системе будет завершена в течение минуты."),
                                ofSeconds(20));
                    } catch (AssertionError error) {
                        updateButton.shouldBe(visible).shouldHave(text("Обновить")).click();
                    }
                }
            }
        } else {
            checkWelcomeMessageOnMainPage();
        }
        return this;
    }

    @Step("Нажать на кнопку 'Обновить' в экранной форме системного оповещения если модальное окно не появилось")
    public MainPage clickRefreshButtonIfModalWindowNotPresent() {
        boolean isStillTextPresent = notificationScreenForFirstEntrance
                .has(text("Регистрация в системе будет завершена в течение минуты."));
        if (isStillTextPresent) {
            try {
                checkTheDisplayNotificationScreenAboutRegistryProcess();
                notificationScreenForFirstEntrance.shouldNotHave(text("Регистрация в системе будет завершена в течение минуты."),
                        ofSeconds(20));
            } catch (AssertionError e) {
                updateButton.shouldBe(visible).shouldHave(text("Обновить")).click();
            }
        } else {
            checkWelcomeMessageOnMainPage();
        }
        return this;
    }

    @Step("Проверить присутствие на главной странице бокового сайдбара содержащего в себе 'Главная, Госуслуги и функции, Информация и аналитика' ")
    public void checkVisibleSidebar() {
        ElementsCollection elements = $$(".nav-item__text")
                .shouldHave(
                        texts("Главная", "Госуслуги и функции", "Информация и аналитика"),
                        ofSeconds(15)
                );

        elements.asFixedIterable().forEach(element -> element.shouldBe(visible));

        List<String> actualTexts = elements.texts();
        List<String> expectedTexts = List.of("Главная", "Госуслуги и функции", "Информация и аналитика");
        assertThat(actualTexts).containsExactlyInAnyOrderElementsOf(expectedTexts);
    }

    @Step("Проверить отображение на главной странице актуальной даты")
    public MainPage checkActualDateOfMainPage() {
        String actualDate = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));//ZoneId.of("Europe/Moscow") подставить вместо ZoneOffset.UTC для перехода на московский часовой пояс
        currentDateOnMainPage.shouldHave(text(actualDate));
        return this;
    }

    @Step("Проверить отображение на главной странице блока с системными ссылками")
    public MainPage checkSystemLinkBlockOfMainPage() {
        systemLinkBlock.$$("a").findBy(attribute("href", SPS_UP.toString()));
        systemLinkBlock.$$("a").findBy(attribute("href", MAYORS_PORTAL.toString()));
        systemLinkBlock.$$("a").findBy(attribute("href", IAS_UGD.toString()));
        systemLinkBlock.$$("a").findBy(attribute("href", DIGITAL_TWIN.toString()));
        systemLinkBlock.$$("a").findBy(attribute("href", MOS_EDO.toString()));
        systemLinkBlock.$$("a").findBy(attribute("href", GRADCOMPLEX.toString()));
        return this;
    }

    @Step("Проверить отображение на главной странице блока 'Новости' c кнопкой Больше новостей")
    public MainPage checkNewsBlock() {
        checkNewsBlockExist();
        checkMoreNewsButton();
        return this;
    }

    @Step("Проверка отображения на главной странице блока 'Новости'")
    public MainPage checkNewsBlockExist() {
        mainPageCard.shouldHave(text(NEWS.toString()));
        return this;
    }

    @Step("Отметить все уведомления")
    public MainPage markAllNotification() {
        boolean isElementExist = notificationCounter.exists();
        if (isElementExist) {
            openNewsAndNotificationRegistry();
            markAllButton.shouldBe(visible).click();
            firstNotification.shouldBe(visible, ofSeconds(5));
            closeNotificationWindow();
            backToMainPage();
            refresh();
            notificationButton.shouldBe(visible);
            notificationCounter.shouldNot(exist);
        }
        return this;
    }

    public MainPage closeNotificationWindow() {
        boolean isWindowExist = continueButton.exists();
        if (isWindowExist) {
            continueButton.shouldBe(visible).click();
        }
        return this;
    }

    @Step("Открыть реестр 'Новости и уведомления'")
    public MainPage openNewsAndNotificationRegistry() {
        notificationButton.shouldBe(visible).click();
        newsAndNotificationHeader.shouldHave(text(NEWS_AND_NOTIFICATIONS.toString()));
        firstNotification.should(exist, ofSeconds(300)).shouldBe(visible, ofSeconds(300));
        return this;
    }

    @Step("Проверка появления уведомления об успешной регистрации")
    public MainPage checkAppearsNotificationOfSuccessfulRegistration() {
        openNewsAndNotificationRegistry();
        firstNotification.shouldHave(text(SUCCESSFULLY.toString()), uiTimeout()).shouldHave(text(REGISTERED.toString()));
        return this;
    }

    @Step("Открыть уведомление об успешной регистрации")
    public MainPage openNotificationOfSuccessfulRegistration() {
        openNewsAndNotificationRegistry();
        firstNotification.shouldHave(text(SUCCESSFULLY.toString())).shouldHave(text(REGISTERED.toString()));
        firstNotificationText.click();
        headerOfNotificationOfSuccessfulRegistrationCard.shouldHave(text(HEADER_OF_SUCCESSFUL_REGISTRATION_CARD.toString()));
        return this;
    }

    @Step("Проверить наличие в карточке уведомления об успешной регистрации описания и файла обучения")
    public MainPage checkTheCompletionOfNotificationCard() {
        openNotificationOfSuccessfulRegistration();
        descriptionOfNotificationOfSuccessfulRegistrationCard.shouldHave(text(DESCRIPTION_OF_SUCCESSFUL_REGISTRATION_CARD.toString()));
        checkForPresenceTrainingFile();
        return this;
    }

    @Step("Ожидание появления всплывающего уведомления об успешной регистрации")
    public MainPage waitingAppearPopUpNotificationOfSuccessfulRegistration() {
        notification.shouldHave(text(SUCCESSFULLY.toString()), ofSeconds(60)).shouldHave(text(REGISTERED.toString()));
        notificationDescription.shouldHave(text(THE_NOTIFICATION_INCLUDES.toString())).shouldHave(text(TRAINING_MATERIALS.toString()));
        return this;
    }


    @Step("Проверка отображения на главной странице блока 'Задачи'")
    public MainPage checkTasksBlockExist() {
        mainPageCard.shouldHave(text(TASKS.toString()));
        return this;
    }

    @Step("Проверить, что созданная новость отображается в блоке 'Новости' на главной")
    public MainPage checkCreatedNewsOnMainPage(String newsTitle) {
        backToMainPageButton.click();
        welcomeMessage.shouldHave(text("Добро пожаловать"), uiTimeout());
        refresh();
        checkNewsBlockExist();
        if (!$(byText(newsTitle)).exists()) {
            moreNewsButton.shouldBe(visible).click();
            checkRedirectToNewsForm();
        }
        $(byText(newsTitle)).shouldBe(visible, uiTimeout());
        return this;
    }

    @Step("Проверка функциональности кнопки 'Больше новостей' в блоке 'Новости'")
    public MainPage checkMoreNewsButton() {
        mainPageCard.shouldHave(text(MORE_NEWS.toString()));
        moreNewsButton.click();
        checkRedirectToNewsForm();
        return this;
    }

    @Step("Проверка редиректа на форму 'Все новости' после нажатия на кнопку 'Больше новостей'")
    public MainPage checkRedirectToNewsForm() {
        allNewsTitle.shouldHave(text(ALL_NEWS.toString()));
        return this;
    }

    @Step("Нажать на кнопку 'Редактировать приложение' для перехода в навигатор")
    public MainPage clickEditAppButton() {
        editAppButton.click();
        return this;
    }

    @Step("Проверка актуального количества реестров в избранном")
    public MainPage compareActualCounterOfFavouriteRegisterBlock() {
        String counterText = mainPageBlocks.get(3).getText();
        Pattern pattern = Pattern.compile("(\\d+)$");
        Matcher matcher = pattern.matcher(counterText);
        int expectedFavRegistersCount = 0;
        if (matcher.find()) {
            expectedFavRegistersCount = Integer.parseInt(matcher.group(1));
        } else {
            throw new RuntimeException("Число не найдено в тексте: " + counterText);
        }
        int actualFavRegistersCount = formRegistersPage.countFavouriteFormRegistersPage();

        assert expectedFavRegistersCount == actualFavRegistersCount :
                "Количество избранных реестров из формы (" + actualFavRegistersCount +
                        ") не совпадает с ожидаемым в блоке избранных реестров на главной странице(" + expectedFavRegistersCount + ")";
        return this;
    }

    @Step("Проверка актуального количества возможностей в избранном")
    public MainPage removeFavouriteActionFromBlock() {
        String counterText = mainPageBlocks.get(4).getText();
        Pattern pattern = Pattern.compile("(\\d+)$");
        Matcher matcher = pattern.matcher(counterText);
        int expectedFavRegistersCount = 0;
        if (matcher.find()) {
            expectedFavRegistersCount = Integer.parseInt(matcher.group(1));
        } else {
            throw new RuntimeException("Число не найдено в тексте: " + counterText);
        }
        favInFavouriteActionsBlock.click();
        int actualFavActionsCount = formActionsPage.countFavouriteFormActionsPage();

        assert (expectedFavRegistersCount - actualFavActionsCount) == 1 :
                "Количество избранных возможностей до удаления возможности (" + expectedFavRegistersCount +
                        ") не совпадает с количеством после удаления (" + actualFavActionsCount + ")";
        return this;
    }

    @Step("Проверка удаления возможности из блока избранного на главной странице")
    public MainPage compareActualCounterOfFavouriteActionsBlock() {
        String counterText = mainPageBlocks.get(4).getText();
        Pattern pattern = Pattern.compile("(\\d+)$");
        Matcher matcher = pattern.matcher(counterText);
        int expectedFavRegistersCount = 0;
        if (matcher.find()) {
            expectedFavRegistersCount = Integer.parseInt(matcher.group(1));
        } else {
            throw new RuntimeException("Число не найдено в тексте: " + counterText);
        }
        int actualFavActionsCount = formActionsPage.countFavouriteFormActionsPage();

        assert expectedFavRegistersCount == actualFavActionsCount :
                "Количество избранных возможностей из формы (" + actualFavActionsCount +
                        ") не совпадает с ожидаемым в блоке избранных возможностей на главной странице(" + expectedFavRegistersCount + ")";
        return this;
    }
}