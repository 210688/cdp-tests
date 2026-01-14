package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.testBase.Cdp2TestBaseForPages;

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
import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;

public class MainPage extends Cdp2TestBaseForPages {

    private static final SelenideElement
            welcomeMessage = $(".bs-text-ex"),
            welcomeUserMessage = $("formly-field.surname"),
            informationPlateForFirstEntrance = $("h4.bs-text-ex__h4"),
            informationPlate = $("h1.bs-text-ex__h1"),
            updateButton = $("button.btn-type-basic"),
            currentDateOnMainPage = $(".align-items-end"),
            systemLinkBlock = $("trv-collection-manager.align-items-center"),
            mainPageCard = $("div.card-page-view__card"),
            notificationButton = $("button.notifications-button"),
            notificationModalWindow = $("div.modal-body"),
            seeAllNotificationButton = $(byText("Посмотреть все")),
            markAllButton = $(byText("Отметить все")),
            newsAndNotificationHeader = $("bs-text-ex__h1"),
            mainPageFavouriteActionsBlock = $(("formly-field.container_shadows"), 4),
            favInFavouriteActionsBlock = mainPageFavouriteActionsBlock.$(("div.checked"), 3),
            moreNewsButton = $(byText("Больше новостей")),
            editAppButton = $("button[title='Редактировать приложение']"),
            backToMainPageButton = $("a.logo"),
            alertMessage = $("div[role='alert']"),
            allNewsTitle = $("h3.bs-text-ex__h3");
    private static final ElementsCollection
            mainPageBlocks = $$("h3.bs-text-ex__h3");

    @Step("Вернуться на главную страницу")
    public MainPage backToMainPage() {
        backToMainPageButton.click();
        checkVisibleMessageForTestUser();
        return this;
    }

    @Step("Проверить приветственное сообщение после успешной авторизации")
    public void checkVisibleMessage() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Номоконов Семён Данилович!"));
    }

    @Step("Проверить приветственное сообщение после успешной авторизации")
    public MainPage checkVisibleMessageForTestUser() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Сороквосемь"), ofSeconds(15));
        return this;
    }

    @Step("Проверить приветственное сообщение после успешной авторизации для нового пользователя")
    public MainPage checkVisibleMessageForNewTestUser() {
        welcomeMessage.shouldHave(text("Добро пожаловать"), ofSeconds(15));
        return this;
    }

    @Step("Проверить приветственное сообщение по истечению минуты")
    public MainPage checkVisibleMessageAfterOneMinute() {
        welcomeUserMessage.shouldHave(text("Добро пожаловать, Сорокпять"), ofSeconds(15));
        return this;
    }

    @Step("Проверить отсутствие приветственного сообщения на главной странице")
    public MainPage checkThatNoVisibleMessageOnMainPage() {
        welcomeUserMessage.shouldNotHave(text("Добро пожаловать"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением 'Формирование заявки на регистрацию займет не более 1 минуты'")
    public MainPage checkPresenceOfInformationPlateForNewTestUser() {
        informationPlateForFirstEntrance.shouldHave(text("Формирование заявки на регистрацию займет не более 1 минуты"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением о необходимости оформления заявки на регистрацию")
    public MainPage checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage() {
        informationPlate.shouldHave(text("Заполните заявку на регистрацию"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением об успешной отправке")
    public MainPage checkPresenceOfInformationPlateWithMessageOfSuccessfulSending() {
        informationPlate.shouldHave(text("Заявка на регистрацию отправлена на проверку"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением о необходимости доработки заявки на регистрацию")
    public MainPage checkPresenceOfInformationPlateWithNeedToReviseMessage() {
        informationPlate.shouldHave(text("Заявка на регистрацию требует доработки"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением об успешном завершении регистрации")
    public MainPage checkPresenceOfInformationPlateWithSuccessfulCompleteOfRegistration() {
        informationPlate.shouldHave(text("Регистрация успешно завершена"), ofSeconds(15));
        return this;
    }

    @Step("Проверить наличие информационной плашки с сообщением об отклонении заявки на регистрацию")
    public MainPage checkPresenceOfInformationPlateWithRejectionOfRegistration() {
        informationPlate.shouldHave(text("Заявка на регистрацию отклонена"), ofSeconds(15));
        return this;
    }

    @Step("Проверка появления уведомления о необходимости заполнения задачи на регистрацию по истечении минуты и нажатия на кнопку 'Обновить'")
    public MainPage checkNotificationAfterRefreshButton() {
        boolean isTextPresent = informationPlateForFirstEntrance
                .has(text("Формирование заявки на регистрацию займет не более 1 минуты"));
        if (isTextPresent) {
            try {
                checkPresenceOfInformationPlateForNewTestUser();
                informationPlateForFirstEntrance.shouldNotHave(text("Формирование заявки на регистрацию займет не более 1 минуты"),
                        ofSeconds(70));
            } catch (AssertionError e) {
                updateButton.shouldBe(visible).click();
                sleep(2000);
                boolean isTextStillPresent = informationPlateForFirstEntrance
                        .has(text("Формирование заявки на регистрацию займет не более 1 минуты"));
                if (isTextStillPresent) {
                    try {
                        refresh();
                        sleep(2000);
                        informationPlateForFirstEntrance.shouldNotHave(text("Формирование заявки на регистрацию займет не более 1 минуты"),
                                ofSeconds(10));
                    } catch (AssertionError error) {
                        updateButton.shouldBe(visible).click();
                    }
                }
            }
        } else {
            checkVisibleMessageAfterOneMinute();
            checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
        }
        return this;
    }
        /*while (true) {
            boolean isTextPresent = informationPlate.has(text("Формирование заявки на регистрацию займет не более 1 минуты"));

            if (isTextPresent) {
                // Запоминаем время появления текста
                Instant startTime = Instant.now();

                // Ждем, пока не пройдет минута или пока текст не исчезнет
                while (true) {
                    boolean stillPresent = informationPlate.has(text("Формирование заявки на регистрацию займет не более 1 минуты"));
                    if (!stillPresent) {
                        // Текст исчез, можно идти дальше
                        break;
                    }
                    // Проверяем, не прошло ли уже 1 минуту
                    Duration elapsed = Duration.between(startTime, Instant.now());
                    if (elapsed.compareTo(Duration.ofMinutes(1)) >= 0) {
                        // Минуту прошли, пора обновлять
                        updateButton.click();
                        break; // выйти из внутреннего цикла, чтобы проверить снова
                    }
                }
            } else {
                // Текста нет — считаем, что задача выполнена
                checkVisibleMessageAfterOneMinute();
                break;
            }

            restartCount++;
            if (restartCount > MAX_RESTARTS) {
                throw new RuntimeException("Превышено количество попыток ожидания исчезновения уведомления");
            }
        }*/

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

    @Step("Проверка появления уведомления 'Статус вашей заявки изменился на \"На рассмотрении\"'")
    public MainPage checkAlertMessage() {
        alertMessage.shouldHave(text("Статус вашей заявки изменился на "))
                .shouldHave(text(" \"На рассмотрении\" "));
        return this;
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
        openNotificationWindow();
        notificationModalWindow.shouldBe(visible);
        seeAllNotificationButton.shouldBe(visible).click();
        newsAndNotificationHeader.shouldHave(text(NEWS_AND_NOTIFICATIONS.toString()));
        markAllButton.shouldBe(visible).click();
        return this;
    }

    @Step("Открыть окно уведомлений")
    public MainPage openNotificationWindow() {
        notificationButton.shouldBe(visible).click();
        return this;
    }

    @Step("Проверка отображения на главной странице блока 'Задачи'")
    public MainPage checkTasksBlockExist() {
        mainPageCard.shouldHave(text(TASKS.toString()));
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
        String counterText = mainPageBlocks.get(4).getText();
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
        String counterText = mainPageBlocks.get(5).getText();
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
        String counterText = mainPageBlocks.get(5).getText();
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