package pages.cdp2;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.CollectionCondition.texts;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.error.ShouldBe.shouldBe;

public class MainPage {
    private static final SelenideElement
            welcomeMessage = $(".bs-text-ex");


    @Step("Проверить приветственное сообщение после успешной авторизации")
    public void checkVisibleMessage() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Номоконов Семён Данилович!"));
    }
    @Step("Проверить приветственное сообщение после успешной авторизации")
    public void checkVisibleMessageForIlya() {
        welcomeMessage.shouldHave(text("Добро пожаловать, Козлов Илья Сергеевич!"),ofSeconds(15));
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
}