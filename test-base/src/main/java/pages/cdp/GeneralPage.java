package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableInRegisters;
import data.enums.RegistersList;
import io.qameta.allure.Step;
import lombok.NonNull;


import java.util.List;

import static com.codeborne.selenide.CollectionCondition.*;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebSecureUrl;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.step;
import static java.time.Duration.ofMinutes;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GeneralPage {

    private final SelenideElement
            registryCardsTable = $("table.search-result-table tr"),
            formRegistration = $(".form-horizontal"),
            createUser = $("button[class='btn btn-primary m-r-sm']");


    private final ElementsCollection
            checkingTableHeaders = registryCardsTable.$$("th"),
            registryHeaderVerification = $$(".table.search-result-table th");


    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("Нажать на кнопку \"Создать пользователя\"")
    public GeneralPage clickCreateUser() {
        createUser.should(visible).click();
        return this;
    }

    @Step("Проверить открытие страницы регистрации пользователя")
    public void checkRegistrationPage() {
        formRegistration.should(visible, ofMinutes(3));
    }


    @Step("Проверить открытие страницы восстановления пароля по Логину или Email")
    public void checkOpenRestorePassword() {
        open(getWebSecureUrl());
        $(".login-page__login").click();
        $(".restore_open").click();
    }

    @Step("Проверить сообщение об успешном восстановлении пароля")
    public void checkMessageRestorePassword() {
        $("#inputLogin").val("user_tests");
        $(".btn-primary block").click();
    }

    @Step("Проверить наличие карточек в реестре, отображаются заголовки таблицы {list}")
    public void verifyRegistryContainsCardsAndTableHeaders(RegistersList registerName, List<String> list) {
        switchToWindow();
        checkTableFieldDataSize();
        checkTableHeadersMatchExpected(list);
        attachScreenshotRegister(registerName);
    }

    private void checkTableFieldDataSize() {
        registryHeaderVerification.shouldHave(sizeLessThanOrEqual(1));
    }

    private void checkTableHeadersMatchExpected(List<String> expectedHeaders) {
        String table = String.join(", ", expectedHeaders);
        checkingTableHeaders.shouldHave(textsInAnyOrder(expectedHeaders));
    }

    private void attachScreenshotRegister(@NonNull RegistersList registerName) {
        attachScreenshot("Скриншот реестра" + " " + registerName.value());
    }

    /**
     * Метод проверки заголовков в реестрах, который проверят,
     * что каждый заголовок соответствует своему значению
     * (Пример:Заголовок Дело, находится на 2 позиции, а не на 1.)
     *
     * @return headingTableInRegistry - получение заголовков в реестре
     * @checkColumnHeaderInRegistry - соответствие заголовка колонки ожидаемому значению
     * @checkHeaderInRegistry - Проверка заголовков
     */
    private ElementsCollection getHeadingTableInRegistry() {
        switchToWindow();
        return registryHeaderVerification;
    }

    public void checkColumnHeaderInRegistry(HeaderTableInRegisters expectedRegistryHeader, int index) {
        ElementsCollection headers = getHeadingTableInRegistry();
        String actualCardHeader = headers.get(index).getText();

        String errorMessage = String.format("Заголовок карточки реестра с индексом %d не соответствует ожидаемому. " +
                        "Ожидаемый заголовок: %s, Фактический заголовок: %s",
                index, expectedRegistryHeader.getValue(), actualCardHeader);

        step("Проверить, что заголовок '" + expectedRegistryHeader.getValue()
                + "' соответствует ожидаемому. Фактическое значение: " + actualCardHeader, () -> {
            assertEquals(expectedRegistryHeader.getValue(), actualCardHeader, errorMessage);
        });
    }

    public void checkHeaderTableInRegistry(HeaderTableInRegisters[] headers) {
        step("Проверить заголовки и наполнение реестра карточками", () -> {
            for (int i = 0; i < headers.length; i++) {
                checkColumnHeaderInRegistry(headers[i], i);
                registryHeaderVerification.shouldHave(sizeGreaterThanOrEqual(1));
                attachScreenshot("Скриншот реестра");
            }
        });
    }
}
