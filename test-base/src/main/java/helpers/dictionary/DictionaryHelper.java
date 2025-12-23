package helpers.dictionary;

import java.util.Arrays;
import java.util.List;

import models.cdp.dicts.DictionarElement.DictionaryData;
import models.cdp.dicts.DictionarElement.DictionaryData.ValueDict;
import models.cdp.dicts.DictionarElement.DictionaryData.ValueDict.Element;
import models.cdp.dicts.DictionaryAttributes;
import utils.RandomUtils;

import static api.steps.cdp.dictionary.DictionarySteps.getDictionaryData;
import static api.steps.cdp.dictionary.DictionarySteps.saveDictionary;
import static helpers.factories.DictsItemTestFactory.createItem;
import static io.qameta.allure.Allure.step;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.RandomUtils.randomDigits;
import static utils.RandomUtils.getRandomString;


public class DictionaryHelper {
    private static final String NICK_DICT = "autotest_dictionary_edit";
    private static final String EDIT_DICT = "autotest_editing";

    public String generateRandomCode() {
        return RandomUtils.randomDigits(2);
    }

    public String generateRandomName() {
        return getRandomString(8);
    }

    public void createElementDict(String code, String name, String system, String group, int expectedResponseCode) {
        step("Создать элемент в справочнике " + EDIT_DICT, () -> {
            DictionaryData dataEditDictionary = createDictionaryElement(code, name, system, group);
            saveDictionary(dataEditDictionary, expectedResponseCode);
        });
    }

    public void markItemAsDeleted(String elementId, String code, String name, String system, String group) {
        step("Удалить элемент в справочнике" + EDIT_DICT, () -> {
            DictionaryData dataEditDictionaryDelete = deleteDictionaryEntryWithId(code, name, system, group, elementId);
            saveDictionary(dataEditDictionaryDelete, SC_OK);
        });
    }

    public DictionaryAttributes[] getDictionaryItems(String nickDict) {
        return getDictionaryData(nickDict, SC_OK);
    }

    public String getElementId(DictionaryAttributes[] dictionaryItems) {
        return Arrays.stream(dictionaryItems)
                .map(DictionaryAttributes::id)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Не удалось найти ни одного элемента"));
    }

    private DictionaryData createDictionaryElement(String code, String name, String system, String group) {
        Element element = createElement(code, name, system, group, 0);
        DictionaryData.ValueDict valueDict = new DictionaryData.ValueDict()
                .setNickDict(EDIT_DICT)
                .setElement(element);
        return new DictionaryData().setValueDict(valueDict);
    }

    private DictionaryData deleteDictionaryEntryWithId(String code, String name, String system, String group, String elementId) {
        Element element = createElement(code, name, system, group, 1).setElementId(elementId);
        ValueDict valueDict = new ValueDict()
                .setNickDict(EDIT_DICT)
                .setElement(element);
        return new DictionaryData().setValueDict(valueDict);
    }

    private Element createElement(String code, String name, String system, String group, int deleted) {
        List<ValueDict.DictEntry> valuesList = List.of(
                createItem("code", code),
                createItem("name", name),
                createItem("system", system),
                createItem("group", group)
        );
        return new Element().setValues(valuesList).setDeleted(deleted);
    }
}

