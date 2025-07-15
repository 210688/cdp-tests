package utils;

import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.webdriver;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class CustomAssertionsUi {
    public static void checkElementWithText(String text) {
        System.out.println("Проверка наличия текста: " + text);
        $x("//*[contains(text(),'" + text + "')]")
                .shouldBe(visible.because("Элемент с текстом '" + text + "' должен быть виден на странице"), defaultTimeout());

    }

    @Step("Проверка наличия элемента с текстом '{text}'")
    public static void verifyTextExists(String text) {
        try {
            checkElementWithText(text);
        } catch (Throwable e) {
            String errorMsg = String.format(
                    "Элемент с текстом '%s' не найден.\n" +
                            "▸ Проверьте:\n" +
                            "  1. Корректность текста\n" +
                            "  2. Загрузилась ли страница полностью\n" +
                            "  3. Нет ли динамической подгрузки\n" +
                            "▸ URL: %s",
                    text, webdriver().driver().url()
            );
            throw new AssertionError(errorMsg, e);
        }
    }
}
