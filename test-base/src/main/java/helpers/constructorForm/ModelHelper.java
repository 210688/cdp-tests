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
import static steps.ShablonObjectSteps.createModelDictionary_new;

/**
 * Вспомогательный класс для создания тестовых форм в конструкторе форм с различными настройками
 */
public class ModelHelper {
    // =========================================================================
    // КОНСТАНТЫ ДЛЯ ТЕСТИРОВАНИЯ
    // =========================================================================

    /**
     * Аттрибуты словаря по умолчанию 1
     */
    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");

    /**
     * Элемент словаря по умолчанию 1
     */
    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(
            1,
            "Тестовый элемент для проверки заполнения 1",
            1
    );

    /**
     * Элемент словаря по умолчанию 2
     */
    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(
            2,
            "Тестовый элемент для проверки заполнения 2",
            2
    );

    // =========================================================================
    // ВНУТРЕННИЕ КЛАССЫ ДАННЫХ
    // =========================================================================

    /**
     * Результат создания тестовой формы
     */
    public static class FormSetupResult {
        private final int dictionaryId;
        private final DictionaryModel dictionaryModel;

        public FormSetupResult(int dictionaryId, DictionaryModel dictionaryModel) {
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
     * Данные тестового элемента словаря
     */
    public record TestElementData(int id, String name, int order) {

        /**
         * Преобразует данные тестового элемента в объект Element
         */
        public Element toElement() {
            return new Element(Arrays.asList(id, name, order));
        }
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - полная версия с выбором типа объекта
     * Используется для сложных тестов с кастомными элементами и атрибутами
     *
     * @param formRegistry      реестр форм для регистрации
     * @param withFileAttribute true - добавить файловый атрибут
     * @param elementsData      кастомные элементы формы
     * @param attributes        названия атрибутов (ID, NAME, DESCRIPTION и т.д.)
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, boolean withFileAttribute,
            List<TestElementData> elementsData, String... attributes) {

        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute,
                elementsData, Arrays.asList(attributes));
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - полная версия
     * Используется для дебаг тестов с кастомными настройками
     *
     * @param objectType        тип объекта словаря
     * @param withFileAttribute true - добавить файловый атрибут
     * @param elementsData      кастомные элементы словаря
     * @paramattributes названия атрибутов (ID, NAME, DESCRIPTION и т.д.)
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, boolean withFileAttribute,
            List<TestElementData> elementsData, String... attributes) {

        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute,
                elementsData, Arrays.asList(attributes));
    }

    // =========================================================================
    // ВЕРСИИ С ЭЛЕМЕНТАМИ ПО УМОЛЧАНИЮ
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - с элементами по умолчанию
     * Использует атрибуты по умолчанию (ID, NAME, ORD) если не указаны кастомные
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, boolean withFileAttribute, String... attributes) {

        String[] finalAttributes = attributes.length > 0 ? attributes : DEFAULT_ATTRIBUTES.toArray(new String[0]);

        return setupTestDictionaryWithCleanup(formRegistry, objectType, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), finalAttributes);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - с элементами по умолчанию
     * Использует атрибуты по умолчанию (ID, NAME, ORD) если не указаны кастомные
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, boolean withFileAttribute, String... attributes) {

        String[] finalAttributes = attributes.length > 0 ? attributes : DEFAULT_ATTRIBUTES.toArray(new String[0]);

        return setupTestDictionaryWithoutCleanup(objectType, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), finalAttributes);
    }

    // =========================================================================
    // ВЕРСИИ БЕЗ ФАЙЛОВОГО АТРИБУТА
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - без файлового атрибута
     * Удобно когда файловые операции не тестируются
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, String... attributes) {

        return setupTestDictionaryWithCleanup(formRegistry, objectType, false, attributes);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - без файлового атрибута
     * Удобно когда файловые операции не тестируются
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, String... attributes) {

        return setupTestDictionaryWithoutCleanup(objectType, false, attributes);
    }

    // =========================================================================
    // МИНИМАЛЬНЫЕ ВЕРСИИ
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - минимальная версия
     * Использует элементы по умолчанию, без файлового атрибута
     * Идеально для простых базовых тестов
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry, ObjectType objectType) {
        return setupTestDictionaryWithCleanup(formRegistry, objectType, false);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - минимальная версия
     * Использует элементы по умолчанию, без файлового атрибута
     * Идеально для простых базовых тестов
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        return setupTestDictionaryWithoutCleanup(objectType, false);
    }

    // =========================================================================
    // ВНУТРЕННИЙ МЕТОД РЕАЛИЗАЦИИ
    // =========================================================================

    /**
     * Внутренний метод создания форм
     */
    private static FormSetupResult setupDictionaryInternal(
            int dictionaryId, String code, boolean withFileAttribute,
            List<TestElementData> elementsData, List<String> attributes) {

        createModelDictionary_new(String.valueOf(dictionaryId), code, withFileAttribute, 200);

        List<Element> elements = elementsData.stream()
                .map(TestElementData::toElement)
                .collect(Collectors.toList());

        DictionaryModel dictionaryElementData = new DictionaryModel(attributes, elements);
        return new FormSetupResult(dictionaryId, dictionaryElementData);
    }
}


