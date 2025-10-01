package helpers.constructorForm;

import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ObjectFactory.ObjectType;
import models.constructorForm.ObjectDto;
import models.constructorForm.attributes.Attribute;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static steps.ShablonObjectSteps.*;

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
            List<TestElementData> elementsData, List<String> attributes) {

        validateAttributes(attributes);

        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute,
                elementsData, attributes);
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
            List<TestElementData> elementsData, List<String> attributes) {

        validateAttributes(attributes);

        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal(dictionaryId, dto.getCode(), withFileAttribute,
                elementsData, attributes);
    }

    public static FormSetupResult setupTestDictionaryWithoutCleanupAttributes(
            ObjectType objectType, List<TestElementData> elementsData, List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        ObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal1(dictionaryId, dto.getCode(),
                elementsData, attributes, additionalAttributes);
    }

    /**
     * СОЗДАЕТ ОТЧЕТ С ОЧИСТКОЙ - минимальная версия
     * Использует переданный dictionaryId для привязки отчета к словарю
     */
    public static ReportSetupResult setupTestReportWithCleanup(FormRegistry formRegistry, ObjectType reportType, int dictionaryId) {
        ObjectDto object = createObject(reportType);
        int reportId = object.getId();
        String code = object.getCode();
        formRegistry.register(reportId);
        createModelReport(String.valueOf(reportId), code, dictionaryId, 200);
        return new ReportSetupResult(reportId, code);
    }

    /**
     * СОЗДАЕТ ОТЧЕТ БЕЗ ОЧИСТКИ - минимальная версия
     * Использует переданный dictionaryId для привязки отчета к словарю
     */
    public static ReportSetupResult setupTestReportWithoutCleanup(
            ObjectType reportType, int dictionaryId) {

        ObjectDto object = createObject(reportType);
        int reportId = object.getId();
        String code = object.getCode();

        createModelReport(String.valueOf(reportId), code, dictionaryId, 200);
        return new ReportSetupResult(reportId, code);
    }

    // =========================================================================
    // ВЕРСИИ С ЭЛЕМЕНТАМИ ПО УМОЛЧАНИЮ АТРИБУТЫ ОБЯЗАТЕЛЬНЫ
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - с элементами по умолчанию
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     *
     * @param attributes названия атрибутов обязательный параметр
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, boolean withFileAttribute, List<String> attributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithCleanup(formRegistry, objectType, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), attributes);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - с элементами по умолчанию
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     *
     * @param attributes названия атрибутов обязательный параметр
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, boolean withFileAttribute, List<String> attributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithoutCleanup(objectType, withFileAttribute,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), attributes);
    }

    // =========================================================================
    // ВЕРСИИ БЕЗ ФАЙЛОВОГО АТРИБУТА АТРИБУТЫ ОБЯЗАТЕЛЬНЫ
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - без файлового атрибута
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     * Удобно когда файловые операции не тестируются
     *
     * @param attributes названия атрибутов обязательный параметр
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, List<String> attributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithCleanup(formRegistry, objectType, false, attributes);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - без файлового атрибута
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     * Удобно когда файловые операции не тестируются
     *
     * @param attributes названия атрибутов обязательный параметр
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, List<String> attributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithoutCleanup(objectType, false, attributes);
    }

    // =========================================================================
    // МИНИМАЛЬНЫЕ ВЕРСИИ С АТРИБУТАМИ ПО УМОЛЧАНИЮ
    // =========================================================================

    /**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - минимальная версия
     * Использует элементы и атрибуты по умолчанию, без файлового атрибута
     * Идеально для простых базовых тестов
     */
    public static FormSetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry, ObjectType objectType) {
        return setupTestDictionaryWithCleanup(formRegistry, objectType, false, DEFAULT_ATTRIBUTES);
    }

    /**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - минимальная версия
     * Использует элементы и атрибуты по умолчанию, без файлового атрибута
     * Идеально для простых базовых тестов
     */
    public static FormSetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        return setupTestDictionaryWithoutCleanup(objectType, false, DEFAULT_ATTRIBUTES);
    }

    // =========================================================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // =========================================================================

    /**
     * Проверяет что переданы атрибуты словаря
     *
     * @throws IllegalArgumentException если атрибуты не переданы
     */
    private static void validateAttributes(List<String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            throw new IllegalArgumentException("Атрибуты словаря обязательны");
        }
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

    private static FormSetupResult setupDictionaryInternal1(
            int dictionaryId, String code, List<TestElementData> elementsData, List<String> attributes) {

        createModelDictionaryAttributes(String.valueOf(dictionaryId), code, 200);

        List<Element> elements = elementsData.stream()
                .map(TestElementData::toElement)
                .collect(Collectors.toList());

        DictionaryModel dictionaryElementData = new DictionaryModel(attributes, elements);
        return new FormSetupResult(dictionaryId, dictionaryElementData);
    }

    /**
     * Внутренний метод создания отчета
     */
    public static class ReportSetupResult {
        private final int reportId;
        private final String reportCode;

        public ReportSetupResult(int reportId, String reportCode) {
            this.reportId = reportId;
            this.reportCode = reportCode;
        }

        public int getReportId() {
            return reportId;
        }

        public String getReportCode() {
            return reportCode;
        }
    }
}

