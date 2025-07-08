import helpers.junit.annotations.CleanupDictionaryAfter;
import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static steps.AssertionService.checkDictionarySizeAndContents;
import static steps.ConstructorFormSteps.*;

public class DictionaryConstructorFormTests {
    //Integer id = getId("DICT_ID");
    //String dictionaryId = String.valueOf(id);

    @Test
    @CleanupDictionaryAfter("DICT_ID")
    @AllureId("28226")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить корректность добавления элементов в тестовый справочник")
    void checkCreateAndDeleteElementDictionaryTest(String dictionaryId) {

        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );

        addElementInDictionaryAutotest(dictionaryId, dictionaryElementData, 200);
        DictionaryModel listElementDictionary = getElementDictionary(dictionaryId, 200);
        checkDictionarySizeAndContents(listElementDictionary, List.of("Тестовый элемент 1", "Тестовый элемент 2"), 2);
        //deleteElementInDictionary(dictionaryId, 200);
    }

    @Test
    @CleanupDictionaryAfter("DICT_ID")
    @AllureId("28449")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    void checkCreateAndCheckDeleteElementDictionaryTest(String dictionaryId) {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(dictionaryId, dictionaryElementData, 200);
        deleteElementInDictionary(dictionaryId, 200);
        DictionaryModel listElementDictionary = getElementDictionary(dictionaryId, 200);
        checkDictionarySizeAndContents(listElementDictionary, List.of(), 0);
    }
}
