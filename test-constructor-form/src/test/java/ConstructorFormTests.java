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
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить корректность добавления элементов в тестовый справочник")
    public void checkCreateAndDeleteElementDictionaryTest() {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );

        addElementInDictionaryAutotest(dictionaryElementData, 200);
        DictionaryModel listElementDictionary = getElementDictionary(200);
        checkDictionarySizeAndContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
        deleteElementInDictionary(200);
    }

    @Test
    @AllureId("28449")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    public void checkCreateAndCheckDeleteElementDictionaryTest() {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(dictionaryElementData, 200);
        deleteElementInDictionary(200);
        DictionaryModel listElementDictionary = getElementDictionary(200);
        checkDictionarySizeAndContents(listElementDictionary, List.of(), 0);
    }
}