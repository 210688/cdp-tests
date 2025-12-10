package helpers.constructorForm;

import api.steps.constructor_form.FormRegistry;
import models.builders.FormBuilder;
import models.builders.configs.DictionaryConfig;
import models.builders.configs.ReportConfig;
import models.constructorForm.*;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import steps.ShablonObjectSteps;

import java.util.List;
import java.util.stream.Collectors;

import static api.steps.constructor_form.ObjectApiClient.createObjectData;

public class FormHelper {

    private static final FormHelper INSTANCE = new FormHelper();
    public static FormHelper getInstance() { return INSTANCE; }

    // Дефолтные элементы и атрибуты для тестов
    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");
    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(1, "Элемент 1", 1);
    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(2, "Элемент 2", 2);

    private FormHelper() {}

    @SuppressWarnings("unchecked")
    public <T> FormResult<T> build(FormBuilder builder) {

        // Создаём базовый объект
        ObjectDto dto = createObject(builder.getObjectType());
        int id = dto.getId();
        String code = dto.getCode();
        String name = dto.getName();
        FormRegistry registry = builder.getRegistry();

        // ===== Dictionary =====
        if (builder.getDictionaryConfig() != null) {
            DictionaryModel model = buildDictionary(id, code, name, builder.getDictionaryConfig(), registry, builder.isCleanup());
            return new FormResult<>(id, (T) model);
        }

        // ===== External Dictionary =====
        if (builder.getExternalDictionaryConfig() != null) {
            ExternalDictionarySetupResult model = buildExternalDictionary(id, registry, builder.isCleanup());
            return new FormResult<>(id, (T) model);
        }

        // ===== Report =====
        if (builder.getReportConfig() != null) {
            ReportSetupResult model = buildReport(id, code, builder.getReportConfig(), registry, builder.isCleanup());
            return new FormResult<>(id, (T) model);
        }

        throw new IllegalStateException("No config provided for building model");
    }

    // ---------------- Internal build methods ----------------

    private DictionaryModel buildDictionary(int id, String code, String name, DictionaryConfig cfg, FormRegistry registry, boolean cleanup) {

        // Создаём атрибуты через API
        ShablonObjectSteps.createModelDictionaryAttributes(
                String.valueOf(id),
                cfg.getCode(),
                cfg.getName(),
                200,
                cfg.getAdditionalAttributes()
        );

        List<Element> elements = cfg.getElements().stream()
                .map(TestElementData::toElement)
                .collect(Collectors.toList());

        if (registry != null && cleanup) {
            registry.register(id);
        }

        // Создаём DictionaryModel с id, атрибутами и элементами
        return new DictionaryModel(cfg.getAttributes(), elements);
    }

    private ExternalDictionarySetupResult buildExternalDictionary(int id, FormRegistry registry, boolean cleanup) {

        ShablonObjectSteps.createExternalDictionary(String.valueOf(id), 200);

        if (registry != null && cleanup) {
            registry.register(id);
        }

        return new ExternalDictionarySetupResult(id);
    }

    private ReportSetupResult buildReport(int id, String code, ReportConfig cfg, FormRegistry registry, boolean cleanup) {

        ShablonObjectSteps.createModelReport(
                String.valueOf(id),
                code,
                cfg.getDictionaryId(),
                cfg.getHttpStatus()
        );

        if (registry != null && cleanup) {
            registry.register(id);
        }

        return new ReportSetupResult(id, code);
    }

    // ---------------- Helper methods ----------------

    private ObjectDto createObject(ObjectFactory.ObjectType type) {
        ObjectDto objectData = ObjectFactory.buildFormData(type); // формируем DTO
        return createObjectData(objectData); // делаем POST-запрос, возвращаем DTO
    }

}



