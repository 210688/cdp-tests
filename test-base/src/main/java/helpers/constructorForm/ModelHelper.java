package helpers.constructorForm;

import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ObjectFactory.ObjectType;
import models.constructorForm.ObjectDto;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.Arrays;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static steps.ShablonObjectSteps.createModelDictionary;

public class ModelHelper {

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
     * Метод создает тестовый словарь с автоматической очисткой после теста
     *
     * @param formRegistry реестр для регистрации на очистку
     * @return результат создания словаря
     */
    public static DictionarySetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry) {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        return setupDictionaryInternal(dictionaryId, dto.getCode());
    }

    /**
     * Метод создает тестовый словарь БЕЗ автоматической очистки
     * Словарь останется в системе после завершения теста
     *
     * @return результат создания словаря
     */
    public static DictionarySetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal(dictionaryId, dto.getCode());
    }

    private static DictionarySetupResult setupDictionaryInternal(int dictionaryId, String code) {

        createModelDictionary(String.valueOf(dictionaryId), code, 200);

        Element testElement1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element testElement2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(testElement1, testElement2)
        );
        return new DictionarySetupResult(dictionaryId, dictionaryElementData);
    }
}