/*
package helpers.constructorForm;

import api.steps.constructorForm2.FormRegistry;
import models.constructorForm.*;
import models.constructorForm.attributes.Attribute;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.List;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static steps.ShablonObjectSteps.*;

*/
/**
 * Вспомогательный класс для создания тестовых форм в конструкторе форм с различными настройками
 *//*

public final class ModelHelperr {

    private static final int HTTP_OK = 200;

    */
/**
     * Атрибуты словаря по умолчанию
     *//*

    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");

    */
/**
     * Элементы словаря по умолчанию
     *//*

    public static final TestElementData DEFAULT_ELEMENT_1 =
            new TestElementData(1, "Тестовый элемент для проверки заполнения 1", 1);

    public static final TestElementData DEFAULT_ELEMENT_2 =
            new TestElementData(2, "Тестовый элемент для проверки заполнения 2", 2);

    private static final List<TestElementData> DEFAULT_ELEMENTS = List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2);

    private ModelHelperr() {
    }

    // =========================================================================
    // EXTERNAL DICTIONARY (внешний справочник)
    // =========================================================================

    */
/**
     * Создает внешний справочник с очисткой (регистрирует в FormRegistry)
     *//*

    public static ExternalDictionarySetupResult setupTestExternalDictionaryWithCleanup(
            FormRegistry formRegistry,
            ObjectType objectType
    ) {
        SuccessObjectDto dto = createAndRegisterIfNeeded(objectType, formRegistry);
        return setupExternalDictionaryInternal(dto.getId());
    }

    */
/**
     * Создает внешний справочник без очистки (без регистрации в FormRegistry)
     *//*

    public static ExternalDictionarySetupResult setupTestExternalDictionaryWithoutCleanup(ObjectType objectType) {
        SuccessObjectDto dto = createObject(objectType);
        return setupExternalDictionaryInternal(dto.getId());
    }

    // =========================================================================
    // DICTIONARY / FORM (обычный словарь)
    // =========================================================================

    */
/**
     * Создает словарь с очисткой — минимальная версия (дефолтные элементы + дефолтные атрибуты)
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry, ObjectType objectType) {
        return setupDictionary(formRegistry, objectType, null, DEFAULT_ELEMENTS, DEFAULT_ATTRIBUTES);
    }

    */
/**
     * Создает словарь без очистки — минимальная версия (дефолтные элементы + дефолтные атрибуты)
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        return setupDictionary(null, objectType, null, DEFAULT_ELEMENTS, DEFAULT_ATTRIBUTES);
    }

    */
/**
     * Создает словарь с очисткой — полная версия (кастомные элементы/атрибуты/доп. атрибуты)
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry,
            ObjectType objectType,
            List<TestElementData> elementsData,
            List<String> attributes,
            Attribute... additionalAttributes
    ) {
        return setupDictionary(formRegistry, objectType, null, elementsData, attributes, additionalAttributes);
    }

    */
/**
     * Создает словарь без очистки — полная версия (кастомные элементы/атрибуты/доп. атрибуты)
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType,
            List<TestElementData> elementsData,
            List<String> attributes,
            Attribute... additionalAttributes
    ) {
        return setupDictionary(null, objectType, null, elementsData, attributes, additionalAttributes);
    }

    */
/**
     * Создает словарь без очистки — с кастомным именем (полная версия)
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType,
            String dictionaryName,
            List<TestElementData> elementsData,
            List<String> attributes,
            Attribute... additionalAttributes
    ) {
        return setupDictionary(null, objectType, dictionaryName, elementsData, attributes, additionalAttributes);
    }

    // =========================================================================
    // REPORT
    // =========================================================================

    */
/**
     * Создает отчет с очисткой (регистрирует в FormRegistry)
     * Использует переданный dictionaryId для привязки отчета к словарю
     *//*

    public static ReportSetupResult setupTestReportWithCleanup(
            FormRegistry formRegistry,
            ObjectType reportType,
            int dictionaryId
    ) {
        return setupReport(formRegistry, reportType, dictionaryId);
    }

    */
/**
     * Создает отчет без очистки (без регистрации в FormRegistry)
     * Использует переданный dictionaryId для привязки отчета к словарю
     *//*

    public static ReportSetupResult setupTestReportWithoutCleanup(ObjectType reportType, int dictionaryId) {
        return setupReport(null, reportType, dictionaryId);
    }

    // =========================================================================
    // INDICATOR (опционально)
    // =========================================================================

    */
/**
     * Создает показатель без очистки
     *//*

    public static SuccessObjectDto createIndicatorWithoutCleanup(ObjectType indicatorType) {
        return createObject(indicatorType);
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================

    private static SuccessObjectDto createAndRegisterIfNeeded(ObjectType objectType, FormRegistry formRegistry) {
        SuccessObjectDto dto = createObject(objectType);
        if (formRegistry != null) {
            formRegistry.register(dto.getId());
        }
        return dto;
    }

    private static FormSetupResult setupDictionary(
            FormRegistry formRegistry,
            ObjectType objectType,
            String dictionaryNameOverride,
            List<TestElementData> elementsData,
            List<String> attributes,
            Attribute... additionalAttributes
    ) {
        validateAttributes(attributes);
        requireNonEmpty(elementsData, "Элементы словаря обязательны");

        SuccessObjectDto dto = createAndRegisterIfNeeded(objectType, formRegistry);

        String dictionaryName = (dictionaryNameOverride != null) ? dictionaryNameOverride : dto.getName();

        return setupDictionaryInternal(
                dto.getId(),
                dto.getCode(),
                dictionaryName,
                elementsData,
                attributes,
                safeVarargs(additionalAttributes)
        );
    }

    private static ReportSetupResult setupReport(FormRegistry formRegistry, ObjectType reportType, int dictionaryId) {
        SuccessObjectDto object = createAndRegisterIfNeeded(reportType, formRegistry);

        int reportId = object.getId();
        String code = object.getCode();

        createModelReport(String.valueOf(reportId), code, dictionaryId, HTTP_OK);
        return new ReportSetupResult(reportId, code);
    }

    private static void requireNonEmpty(List<?> list, String message) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private static void validateAttributes(List<String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            throw new IllegalArgumentException("Атрибуты словаря обязательны");
        }
    }

    private static Attribute[] safeVarargs(Attribute... attrs) {
        return attrs != null ? attrs : new Attribute[0];
    }

    // =========================================================================
    // INTERNAL IMPLEMENTATION — оставляем
    // =========================================================================

    private static FormSetupResult setupDictionaryInternal(
            int dictionaryId,
            String code,
            String name,
            List<TestElementData> elementsData,
            List<String> attributes,
            Attribute... additionalAttributes
    ) {
        createDictionaryAttributes(dictionaryId, code, name, additionalAttributes);

        List<Element> elements = elementsData.stream()
                .map(TestElementData::toElement)
                .toList();

        DictionaryModel dictionaryElementData = new DictionaryModel(attributes, elements);
        return new FormSetupResult(dictionaryId, dictionaryElementData);
    }

    private static void createDictionaryAttributes(int dictionaryId, String code, String name, Attribute... attrs) {
        createModelDictionaryAttributes(String.valueOf(dictionaryId), code, name, HTTP_OK, safeVarargs(attrs));
    }

    private static ExternalDictionarySetupResult setupExternalDictionaryInternal(int externalDictionaryId) {
        createExternalDictionary(String.valueOf(externalDictionaryId), HTTP_OK);
        return new ExternalDictionarySetupResult(externalDictionaryId);
    }

    public static DictionaryModel defaultDictionaryModel() {
        return new DictionaryModel(
                DEFAULT_ATTRIBUTES,
                List.of(DEFAULT_ELEMENT_1.toElement(), DEFAULT_ELEMENT_2.toElement())
        );
    }

    public static List<String> defaultElementNames() {
        return List.of(
                "Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"
        );
    }
}*/
