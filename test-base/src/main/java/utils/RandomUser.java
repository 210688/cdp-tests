package utils;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Selenide.$$;
import static io.qameta.allure.Allure.addAttachment;

public class RandomUser {
    private final ElementsCollection
            userListTable = $$(".table-hover > tbody > tr");

    @Step("Открыть любую карточку пользователя")
    public RandomUser goToRandomUserCard() {
        ensureUserListIsNotEmpty();

        int randomIndex = getRandomIndex(userListTable.size());
        SelenideElement randomCard = findRandomCard(userListTable, randomIndex);

        String userName = randomCard.text();
        String linkName = randomCard.getAttribute("href");
        randomCard.click();
        assert linkName != null;
        addAttachment("Ссылка на карточку пользователя " + userName, linkName);

        return this;
    }

    private void ensureUserListIsNotEmpty() {
        userListTable.shouldHave(sizeGreaterThan(1)
                .because("Список пользователей должен содержать хотя-бы одного пользователя"));
    }

    private int getRandomIndex(int size) {
        return new Random().nextInt(size);
    }


    private static SelenideElement findRandomCard(ElementsCollection userListTable, int randomIndex) {
        return userListTable.get(randomIndex)
                .$$("td")
                .get(1)
                .$("a");
    }
}
