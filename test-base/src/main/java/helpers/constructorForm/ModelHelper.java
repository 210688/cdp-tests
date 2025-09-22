package helpers.constructorForm;

import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ObjectFactory.ObjectType;
import models.constructorForm.ObjectDto;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static steps.ShablonObjectSteps.createModelDictionary;
import static steps.ShablonObjectSteps.createModelDictionary_new;

public class ModelHelper {
    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(1,
            "Тестовый элемент для проверки заполнения 1", 1);
    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(2,
            "Тестовый элемент для проверки заполнения 2", 2);

    public static class DictionarySetupResult {
        private final int dictionaryId;
        private final DictionaryModel dictionaryModel;

        public DictionarySetupResult(int dictionaryId, DictionaryModel dictionaryModel) {
            this.dictionaryId = dictionaryId;
            this.dictionaryModel = dictionaryModel;
        }

        public int getDictionaryId() {
            return dictionaryId;
        }

        public DictionaryModel getDictionaryModel() {
            return dictionaryModel;
        }
    }

    /**
     * Record для описания тестового элемента словаря.
     */
    public record TestElementData(int id, String name, int order) {

        /**
         * Преобразуем данные тестового элемента в объект Element.
         * @return новый объект Element с данными id, name и order
         */
        public Element toElement() {
            return new Element(Arrays.asList(id, name, order));
        }
    }

    // С очисткой (WithCleanup)
    public static DictionarySetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry,
                                                                       boolean withFileAttribute, List<TestElementData> elementsData) {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute, elementsData);
    }

    /**
     * Метод создает тестовый словарь с автоматической очисткой после теста
     * Использует элементы по умолчанию
     */
    public static DictionarySetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry, boolean withFileAttribute) {
        return setupTestDictionaryWithCleanup(formRegistry, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2));
    }

    public static DictionarySetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry) {
        return setupTestDictionaryWithCleanup(formRegistry, false);
    }

    // Без очистки (WithoutCleanup)
    public static DictionarySetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType, boolean withFileAttribute, List<TestElementData> elementsData) {
        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute, elementsData);
    }

    /**
     * Метод создает тестовый словарь БЕЗ автоматической очистки
     * Использует элементы по умолчанию
     */
    public static DictionarySetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType, boolean withFileAttribute) {
        return setupTestDictionaryWithoutCleanup(objectType, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2));
    }

    public static DictionarySetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        return setupTestDictionaryWithoutCleanup(objectType, false);
    }

    private static DictionarySetupResult setupDictionaryInternal(int dictionaryId, String code,
                                                                 boolean withFileAttribute, List<TestElementData> elementsData) {
        createModelDictionary_new(String.valueOf(dictionaryId), code, withFileAttribute, 200);

        List<Element> elements = elementsData.stream()
                .map(TestElementData::toElement)
                .collect(Collectors.toList());

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                elements
        );
        return new DictionarySetupResult(dictionaryId, dictionaryElementData);
    }
}