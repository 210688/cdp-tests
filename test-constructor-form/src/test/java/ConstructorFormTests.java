import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import models.constructor_form.UserInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static utils.SoftAssertUtils.assertAll;

public class ConstructorFormTests {

    @Test
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs")})
    @DisplayName("Получить данные о пользователе")
    @Description("Получить фио, логин, почту, инициалы, разрешения УЗ под которой ведутся работы")
    public void userInfoTest() {
        UserInfo actualUser = userInfo();
        checkUserLogin(actualUser);
    }

    @Test
    @AllureId("28226")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, что элементы добавляются в тестовый справочник и затем происходит удаление элементов")
    public void createAndDeleteElementDictionaryTest() {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryModel = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(dictionaryModel, 200);
        checkDictionarySizeAndElements(dictionaryModel, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
        deleteElementInDictionary(200);
    }
}
