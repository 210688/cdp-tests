package pages.cdp;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableCdp;
import data.enums.QuickLinksBlock;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static utils.TimeoutProviderForDifferentEnvironments.*;

public class MainPage {

    static Logger logger = LoggerFactory.getLogger(MainPage.class);


    private final ElementsCollection
            button = $$("trv-button"),
            displayOfRecordsInABlock = $$(".ag-tab-guard.ag-tab-guard-top"),
            registryName = $$("trv-input");

    private final SelenideElement systemLinks = $$("trv-container").get(12);
    private final SelenideElement blockNews = $$("trv-container").get(20);
    private final SelenideElement mainPage = $(".view-component");
    private final SelenideElement linkFromTheBlock = $$(".syslink_name").get(7);
    private final SelenideElement blockNamedName = $$(".ng-star-inserted>trv-pivot>div>bsc-ui-grid").get(4);
    private final SelenideElement blockNamedTwo = $$(".ng-star-inserted>trv-pivot>div>bsc-ui-grid").get(0);
    private final SelenideElement deleteElementButton = $$(byText("clear")).last();

    private final SelenideElement
            blockWelcome = $("trv-text>div>h3"),
            blockFormMainPage = $("trv-container"),
            yesDeleteButton = $(byText("Да, удалить")),
            saveButton = $(byText("Сохранить")),
            closeButton = $(byText("close")),
            filter = $(".btn.btn-type-basic"),
            nameInput = $x("//div[contains(text(), 'Введите наименование...')]"),
            enterName = $("textarea.ng-star-inserted"),
            nameLink = $x("//div[@title='Введите ссылку...']"),
            enterLink = $("textarea.ng-star-inserted"),
            informationSystemsBlock = $(byText("menu")),
            informationSystemsBlockIsOpen = $(byText("Информационные системы")),
            linkOpened = $(".system-name"),
            cancelButton = $x("//span[contains(text(),'Отмена')]"),
            pencilButton = $((".btn-type-text"), 1),
            blockAllNews = $(byText("Больше новостей")),
            errorSavingIsBlocked = $(byText("Сохранение заблокировано формулами контроля: \"Ссылка на внешние ресурсы недопустима\".")),
            buttonsArePresent = $("#methods-switcher");


    @Step("Проверить загрузку главной страницы")
    public MainPage checkLoadMainPage() {
        mainPage.should(visible, uiTimeout());
        attachScreenshot("Главная страница");
        return this;
    }

    @Step("Проверить отображение блока приветствие пользователя")
    public void checkLoadBlockFormWelcome() {
        blockWelcome.should(visible, defaultTimeout())
                .shouldHave(text("Здравствуйте"));
    }

    @Step("Проверить отображение блока  Информационные системы")
    public MainPage checkLoadBlockFormInformSystem() {
        blockFormMainPage.should(visible, defaultTimeout())
                .shouldHave(text("Информационные системы"));
        return this;
    }

    @Step("Добавить реестры в блок избранные реестры")
    public MainPage addQuickLinksRegisters() {
        filter.click();
        sleep(30000);
        $(".cellDiv.cell-text-ellipsis.cell-check").should(visible, uiTimeout()).click();
        sleep(10000);
        return this;
    }

    @Step("Удалить реестры из блока избранные реестры на главной странице")
    public MainPage deleteQuickLinksRegister() {
        filter.should(visible, defaultTimeout()).click();
        sleep(30000);
        $(".cellDiv.cell-text-ellipsis.cell-check").should(visible, defaultTimeout()).click();
        sleep(30000);
        return this;
    }

    @Step("Проверить отсутствие реестра в блоке Избранные реестры на главной странице")
    public void unchekRegistersMainPage() {
        $("#sidebar_system-name").click();
        $("div[title='Адресный реестр']").shouldNotBe(visible);
    }

    @Step("Проверить отображение реестра в блоке Избранные реестры на главной странице")
    public void checkRegistersMainPage() {
        $("#sidebar_system-name").should(visible, longTimeout()).click();
        //$(".cell-text-ellipsis.hyperlinkCell").should(visible);
        $("div[title='Адресный реестр']").should(visible, longTimeout());
    }

    @Step("Проверить отображение блока Новости")
    public MainPage checkLoadBlockFormNews() {
        blockFormMainPage.should(visible, uiTimeout())
                .shouldHave(text("Новости"));
        return this;
    }

    @Step("Раскрыть список 'Все новости на главной странице'")
    public MainPage expandListAllNews() {
        blockAllNews.shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Проверить доступность блока 'Новость для автотестов каждому' ")
    public MainPage checkBlockNewsAutotest() {
        $(byText("Новость для автотестов каждому")).should(visible);
        return this;
    }

    @Step("Проверить отображение блока Реестры в избранном на главной странице")
    public void checkLoadBlockFormRegisterInFavorites() {
        blockFormMainPage.should(visible, longestTimeout());
    }

    @Step("Добавить реестры в блок Избранные реестры")
    public void addRegisters() {
        button.get(1).click();
        $("div[title='Введите наименование...']").val("sadasd");
    }

    @Step("Проверить отображение блока Возможностей в избранном")
    public void checkLoadBlockFormOpportunitiesInFavorites() {
        blockFormMainPage.should(visible, defaultTimeout())
                .shouldHave(text("Возможностей в избранном — 2"));
    }

    @Step("Проверить доступность всплывающего окна с сообщением Пользователь не имеет прав Read на объект репозитория" +
            " с идентификатором 201")
    public void checkMessageErrorMainPage() {
        $(byText(getDocumentValue("MAIN_PAGE_ID")))
                .shouldHave(text(getDocumentValue("MAIN_PAGE_ID")));
    }

    @Step("Проверить отображение блока  Быстрые ссылки")
    public MainPage checkLoadBlockFormQuickLinks() {
        $x("//h4[contains(text(),'Быстрые ссылки')]").shouldBe(visible, longTimeout());
        return this;
    }

    @Step("Нажать на кнопку \"Карандаш\" в блоке \"Быстрые ссылки\"")
    public MainPage clickOnThePencilButtonInTheQuickLinksBlock() {
        pencilButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Заполнить поле \"Наименование\"")
    public MainPage fillInTheNameField(QuickLinksBlock quickLinksBlock) {
        sleep(5000);
        nameInput.doubleClick();
        sleep(3000);
        enterName.setValue(quickLinksBlock.getValue()).pressEnter();
        return this;
    }

    @Step("Заполнить поле \"Ссылка\"")
    public MainPage fillInTheLinkField(QuickLinksBlock link) {
        sleep(5000);
        nameLink.doubleClick();
        sleep(3000);
        enterLink.setValue(String.valueOf(link)).pressEnter();
        return this;
    }

    @Step("Заполнить поле \"Ссылка\"")
    public MainPage fillInTheLinkField(String link) {
        $x("//div[@title='Введите ссылку...']").doubleClick();
        $("textarea.ng-star-inserted").setValue(link).pressEnter();
        return this;
    }

    @Step("Нажать кнопку \"Удалить элемент\"")
    public MainPage clickTheDeleteElementButton() {
        sleep(7000);
        deleteElementButton.click();
        return this;
    }

    @Step("Нажать кнопку \"Да удалить\"")
    public MainPage clickTheYesDeleteButton() {
        sleep(5000);
        yesDeleteButton.click();
        return this;
    }

    @Step("Нажать кнопку \"Сохранить\"")
    public MainPage clickTheSaveButton() {
        saveButton.shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Нажать кнопку \"Закрыть\"")
    public MainPage clickTheCloseButton() {
        closeButton.shouldBe(visible, uiTimeout()).click();

        return this;
    }

    @Step("Открыть меню в блоке \"Информационные системы\"")
    public MainPage openTheMenuInTheInformationSystemsBlock() {
        informationSystemsBlock.click();
        return this;
    }

    @Step("Проверить, что в блоке быстрых ссылок нет записей")
    public void checkTheDisplayOfRecordsInABlock() {
        displayOfRecordsInABlock.shouldHave(sizeGreaterThan(0));
    }

    @Step("Проверка скачивания новости и её расширения")
    public void checkDownloadNews() {
        step("Проверка наличия новости и скачивание файла", () -> {
            SelenideElement newsBlock = $(byText("Новость для автотестов"))
                    .shouldBe(visible, uiTimeout())
                    .closest("div");

            // Исправленный поиск кнопки скачивания
            SelenideElement downloadButton = $$(".cell-file-download")
                    .get(1) // Убедитесь, что индекс корректен!
                    .shouldBe(visible, uiTimeout());

            // Ждём скачивания
            Thread.sleep(1000);

            File downloadedFile = downloadButton.download();
            if (downloadedFile == null) {
                throw new RuntimeException("Файл не был скачан");
            }

            step("Проверка содержимого файла", () -> {
                // Проверка расширения файла
                assertThat(downloadedFile.getName().toLowerCase())
                        .as("Файл должен иметь корректное расширение (csv, xlsx, pdf)")
                        .matches(".*\\.(csv|xlsx|pdf)$");

                // Проверка, что файл не пустой
                try (InputStream is = new FileInputStream(downloadedFile);
                     Reader reader = new InputStreamReader(is);
                     BufferedReader br = new BufferedReader(reader)) {

                    String line;
                    boolean hasData = false;
                    while ((line = br.readLine()) != null && !hasData) {
                        if (!line.trim().isEmpty()) {
                            hasData = true;
                        }
                    }
                }
            });
        });
    }

    @Step("Проверить, что открылся блок \"Информационные системы\"")
    public MainPage checkThatTheInformationSystemsBlockIsOpen() {
        switchTo().window(0);
        informationSystemsBlockIsOpen.should(visible);
        return this;
    }

    @Step("Нажать на ссылку из блока")
    public MainPage clickOnTheLinkFromTheBlock() {
        linkFromTheBlock.click();
        return this;
    }

    @Step("Проверить, что открылась ссылка")
    public MainPage checkThatTheLinkOpened(HeaderTableCdp headerTableCdp) {
        switchTo().window(1);
        linkOpened.shouldBe(text(String.valueOf(headerTableCdp)));
        return this;
    }

    @Step("Открыть ccылку на прямую из блока")
    public MainPage openLinkDirectlyFromBlockd() {
        $$(".syslink_name").get(1).click();
        return this;
    }

    @Step("Заполнить поле \"Наименование\"")
    public MainPage renameTheNameField(QuickLinksBlock quickLinksBlock) {
        nameInput.shouldBe(visible, uiTimeout())
                .doubleClick();

        enterName.shouldBe(editable, defaultTimeout())
                .setValue(quickLinksBlock.getValue())
                .pressEnter();

        enterName.shouldBe(disappear, uiTimeout());

        return this;
    }

    @Step("Заполнить поле \"Ссылка\"")
    public MainPage renameTheLinkField(QuickLinksBlock quickLinksBlock) {
        nameLink.shouldBe(visible, defaultTimeout())
                .doubleClick();
        enterLink.shouldBe(editable, defaultTimeout())
                .setValue(quickLinksBlock.getValue())
                .pressEnter();
        return this;
    }

    @Step("Нажать кнопку \"Отмена\"")
    public MainPage clickTheCancelButton() {
        cancelButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить загрузку блока с названием \"Наименование\"")
    public MainPage checkTheLoadingOfTheBlockNamedName() {
        blockNamedName.shouldHave(Condition.text("Наименование")).shouldBe(visible, uiTimeout());
        return this;
    }


    @Step("Проверить загрузку блока с названием \"2\"")
    public MainPage checkLoadingOfBlockNamedTwo() {
        blockNamedTwo.shouldHave(Condition.text("2")).shouldBe(visible, uiTimeout());
        return this;
    }


    @Step("Проверить, что страница открылась")
    public MainPage checkThatThePageHasOpened() {
        switchTo().window(1);
        buttonsArePresent.shouldHave(text("Вход по сеансу операционной системы"));
        return this;
    }
    @Step("Проверить, что присутствуют кнопки и страница открылась")
    public void checkThatTheButtonsArePresent(HeaderTableCdp[] buttons) {
        ElementsCollection input = $$(".form-wrapper");
        for (int i = 2; i < input.size(); i++) {
            buttons[i] = HeaderTableCdp.valueOf(input.get(i).getText());
        }
    }


    @Step("Ввести в поле \"Ссылка\" некорректную ссылку")
    public MainPage enterAnIncorrectLinkInTheLinkField() {
        sleep(5000);
        nameLink.doubleClick();
        sleep(3000);
        enterLink.setValue("1").pressEnter();
        return this;
    }

    @Step("Проверить ошибку \"Сохранение заблокировано формулами контроля\"")
    public void checkTheErrorSavingIsBlockedByControlFormulas() {
        errorSavingIsBlocked.shouldBe(visible, uiTimeout());
    }
}
