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

import static steps.AssertionService.checkUserLogin;
import static steps.ConstructorFormSteps.addElementInDictionaryAutotest;
import static steps.ConstructorFormSteps.userInfo;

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
    public void createAndDeleteElementTestDictionary() {
        Element element1 = new Element(Arrays.asList(1, "Добавленный элемент 1", 1, null));
        Element element2 = new Element(Arrays.asList(2, "Добавленный элемент 2", 2, null));

        DictionaryModel dictionaryModel = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD", "PARENT_ID"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(dictionaryModel, 200);
        //TODO как проверять наличие добавленных элементов
    }
}
