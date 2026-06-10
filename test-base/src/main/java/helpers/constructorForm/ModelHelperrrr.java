/*
package helpers.constructorForm;

import api.steps.constructorForm2.FormRegistry;
import models.constructorForm.*;
import models.constructorForm.attributes.Attribute;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.List;
import java.util.stream.Collectors;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static steps.ShablonObjectSteps.*;

*/
/**
 * Вспомогательный класс для создания тестовых форм в конструкторе форм с различными настройками
 *//*

public class ModelHelper {

    */
/**
     * Аттрибуты словаря по умолчанию
     *//*

    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");

    */
/**
     * Элемент словаря по умолчанию 1
     *//*

    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(
            1,
            "Тестовый элемент для проверки заполнения 1",
            1
    );

    */
/**
     * Элемент словаря по умолчанию 2
     *//*

    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(
            2,
            "Тестовый элемент для проверки заполнения 2",
            2
    );

    */
/**
     * СОЗДАЕТ ВНЕШНИй СЛОВАРЬ С ОЧИСТКОЙ
     *
     * @param formRegistry реестр форм для регистрации
     *//*

    public static ExternalDictionarySetupResult setupTestExternalDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType) {

        SuccessObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        return setupExternalDictionaryInternal(dictionaryId);
    }

    */
/**
     * СОЗДАЕТ ВНЕШНИй СЛОВАРЬ БЕЗ ОЧИСТКИ - полная версия
     * Используется для дебаг тестов с кастомными настройками
     *
     * @param objectType тип объекта словаря
     *//*

    public static ExternalDictionarySetupResult setupTestExternalDictionaryWithoutCleanup(ObjectType objectType) {
        SuccessObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupExternalDictionaryInternal(dictionaryId);
    }

    */
/**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - полная версия с выбором типа объекта
     * Используется для сложных тестов с кастомными элементами и атрибутами
     *
     * @param formRegistry         реестр форм для регистрации
     * @param elementsData         кастомные элементы формы
     * @param attributes           названия атрибутов (ID, NAME, DESCRIPTION и т.д.)
     * @param additionalAttributes дополнительные кастомные атрибуты
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType,
            List<TestElementData> elementsData, List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        SuccessObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        String dictionaryName = dto.getName();
        formRegistry.register(dictionaryId);
        return setupDictionaryInternal(dictionaryId, dto.getCode(), dictionaryName,
                elementsData, attributes, additionalAttributes);
    }

    */
/**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - полная версия
     * Используется для дебаг тестов с кастомными настройками
     *
     * @param objectType           тип объекта словаря
     * @param elementsData         кастомные элементы словаря
     * @param attributes           названия атрибутов (ID, NAME, DESCRIPTION и т.д.)
     * @param additionalAttributes дополнительные кастомные атрибуты
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, List<TestElementData> elementsData,
            List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        SuccessObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        String dictionaryName = dto.getName();
        return setupDictionaryInternal(dictionaryId, dto.getCode(), dictionaryName,
                elementsData, attributes, additionalAttributes);
    }

    */
/**
     * СОЗДАЕТ ОТЧЕТ С ОЧИСТКОЙ - минимальная версия
     * Использует переданный dictionaryId для привязки отчета к словарю
     *//*

    public static ReportSetupResult setupTestReportWithCleanup(FormRegistry formRegistry, ObjectType reportType, int dictionaryId) {
        SuccessObjectDto object = createObject(reportType);
        int reportId = object.getId();
        String code = object.getCode();
        formRegistry.register(reportId);
        createModelReport(String.valueOf(reportId), code, dictionaryId, 200);
        return new ReportSetupResult(reportId, code);
    }

    */
/**
     * СОЗДАЕТ ОТЧЕТ БЕЗ ОЧИСТКИ - минимальная версия
     * Использует переданный dictionaryId для привязки отчета к словарю
     *//*

    public static ReportSetupResult setupTestReportWithoutCleanup(ObjectType reportType, int dictionaryId) {
        SuccessObjectDto object = createObject(reportType);
        int reportId = object.getId();
        String code = object.getCode();
        createModelReport(String.valueOf(reportId), code, dictionaryId, 200);
        return new ReportSetupResult(reportId, code);
    }

    */
/**
     * СОЗДАЕТ ПОКАЗАТЕЛЬ БЕЗ ОЧИСТКИ - минимальная версия
     *//*

    public void createIndicatorWithoutCleanup(ObjectType indicatorType) {
        SuccessObjectDto object = createObject(indicatorType);
    }

    // =========================================================================
    // ВЕРСИИ С ЭЛЕМЕНТАМИ ПО УМОЛЧАНИЮ АТРИБУТЫ ОБЯЗАТЕЛЬНЫ
    // =========================================================================

    */
/**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - с элементами по умолчанию
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     *
     * @param attributes           названия атрибутов обязательный параметр
     * @param additionalAttributes дополнительные кастомные атрибуты
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType,
            List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithCleanup(formRegistry, objectType,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), attributes, additionalAttributes);
    }

    */
/**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - с элементами по умолчанию
     * Атрибуты обязательны - использовать DEFAULT_ATTRIBUTES или кастомные
     *
     * @param attributes           названия атрибутов обязательный параметр
     * @param additionalAttributes дополнительные кастомные атрибуты
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        return setupTestDictionaryWithoutCleanup(objectType,
                List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2), attributes, additionalAttributes);
    }

    // =========================================================================
    // МИНИМАЛЬНЫЕ ВЕРСИИ С АТРИБУТАМИ ПО УМОЛЧАНИЮ
    // =========================================================================

    */
/**
     * СОЗДАЕТ СЛОВАРЬ С ОЧИСТКОЙ - минимальная версия
     * Использует элементы и атрибуты по умолчанию
     * Идеально для простых базовых тестов
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(FormRegistry formRegistry, ObjectType objectType) {
        return setupTestDictionaryWithCleanup(formRegistry, objectType, DEFAULT_ATTRIBUTES);
    }

    */
/**
     * СОЗДАЕТ СЛОВАРЬ БЕЗ ОЧИСТКИ - минимальная версия
     * Использует элементы и атрибуты по умолчанию
     * Идеально для простых базовых тестов
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(ObjectType objectType) {
        return setupTestDictionaryWithoutCleanup(objectType, DEFAULT_ATTRIBUTES);
    }

    // =========================================================================
    // ВЕРСИИ БЕЗ ДОПОЛНИТЕЛЬНЫХ АТРИБУТОВ
    // =========================================================================

    */
/**
     * Создает словарь с очисткой - без дополнительных атрибутов с кастомными данными в словаре
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType,
            List<TestElementData> elementsData, List<String> attributes) {

        return setupTestDictionaryWithCleanup(formRegistry,
                objectType,
                elementsData,
                attributes,
                new Attribute[0]);
    }

    */
/**
     * Создает словарь без очистки - без дополнительных атрибутов с кастомными данными в словаре
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, List<TestElementData> elementsData, List<String> attributes) {

        return setupTestDictionaryWithoutCleanup(objectType, elementsData, attributes, new Attribute[0]);
    }

    */
/**
     * Создает словарь с очисткой - с элементами по умолчанию, без дополнительных атрибутов
     *//*

    public static FormSetupResult setupTestDictionaryWithCleanup(
            FormRegistry formRegistry, ObjectType objectType, List<String> attributes) {

        return setupTestDictionaryWithCleanup(formRegistry, objectType, attributes, new Attribute[0]);
    }

    */
/**
     * Создает словарь без очистки - с элементами по умолчанию, без дополнительных атрибутов
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, List<String> attributes) {

        return setupTestDictionaryWithoutCleanup(objectType, attributes, new Attribute[0]);
    }

    */
/**
     * Создает словарь без очистки - с кастомным именем
     *//*

    public static FormSetupResult setupTestDictionaryWithoutCleanup(
            ObjectType objectType, String dictionaryName, List<TestElementData> elementsData,
            List<String> attributes, Attribute... additionalAttributes) {

        validateAttributes(attributes);

        SuccessObjectDto dto = createObject(objectType);
        int dictionaryId = dto.getId();
        return setupDictionaryInternal(dictionaryId, dto.getCode(), dictionaryName,
                elementsData, attributes, additionalAttributes);
    }

    // =========================================================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // =========================================================================

    */
/**
     * Проверяет что переданы атрибуты словаря
     *
     * @throws IllegalArgumentException если атрибуты не переданы
     *//*

    private static void validateAttributes(List<String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            throw new IllegalArgumentException("Атрибуты словаря обязательны");
        }
    }

    // =========================================================================
    // ВНУТРЕННИЙ МЕТОД РЕАЛИЗАЦИИ
    // =========================================================================

    */
/**
     * Внутренний метод создания форм
     *//*

    private static FormSetupResult setupDictionaryInternal(
            int dictionaryId, String code, String name, List<TestElementData> elementsData,
            List<String> defaultAttributes, Attribute... additionalAttributes) {

        createModelDictionaryAttributes(String.valueOf(dictionaryId), code, name,
                200, additionalAttributes);

        List<Element> elements = elementsData.stream()
                .map(TestElementData::toElement)
                .collect(Collectors.toList());

        DictionaryModel dictionaryElementData = new DictionaryModel(defaultAttributes, elements);
        return new FormSetupResult(dictionaryId, dictionaryElementData);
    }

    private static ExternalDictionarySetupResult setupExternalDictionaryInternal(int externalDictionaryId) {
        createExternalDictionary(String.valueOf(externalDictionaryId), 200);
        return new ExternalDictionarySetupResult(externalDictionaryId);
    }
}
*/
