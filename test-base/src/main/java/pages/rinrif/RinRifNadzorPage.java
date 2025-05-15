package pages.rinrif;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.RegistersList;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.switchTo;
import static io.qameta.allure.Allure.addAttachment;

public class RinRifNadzorPage {

    private static final Logger logger = LoggerFactory.getLogger(RinRifNadzorPage.class);

    private final ElementsCollection
            resultsAllCardsInRegistry = $$(".search-result-table > tbody > tr");

    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("Перейти в случайную  карточку реестра {registerName}")
    public void goToCardRegistryTzLaboratories(RegistersList registerName) {
        switchToWindow();
        Random random = new Random();
        int randomRowIndex = random.nextInt(5);
        SelenideElement cardLinkElement = resultsAllCardsInRegistry.get(randomRowIndex).$$("td").get(6).$("a");
        String linkName = cardLinkElement.getAttribute("href");
        cardLinkElement.click();
        assert linkName != null;
        addAttachment("Ссылка на карточку " + registerName, linkName);
    }
}
