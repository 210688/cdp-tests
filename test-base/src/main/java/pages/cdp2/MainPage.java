package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.texts;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class MainPage {
    private static final SelenideElement
            welcomeMessage = $(".bs-text-ex");


    @Step("Проверить приветственное сообщение после успешной авторизации")
    public void checkVisibleMessage() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Номоконов Семён Данилович!"));
    }

    @Step("Проверить приветственное сообщение после успешной авторизации")
    public MainPage checkVisibleMessageForTestUser() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Сороквосемь !"), ofSeconds(15));
        return this;
    }

    @Step("Проверить присутствие на главной странице бокового сайдбара содержащего в себе 'Главная, Госуслуги и функции, Информация и аналитика' ")
    public void checkVisibleSidebar() {
        ElementsCollection elements = $$(".nav-item__text")
                .shouldHave(
                        texts("Главная", "Госуслуги и функции", "Информация и аналитика"),
                        defaultTimeout()
                );

        elements.asFixedIterable().forEach(element -> element.shouldBe(visible));

        List<String> actualTexts = elements.texts();
        List<String> expectedTexts = List.of("Главная", "Госуслуги и функции", "Информация и аналитика");
        assertThat(actualTexts).containsExactlyInAnyOrderElementsOf(expectedTexts);
    }

}