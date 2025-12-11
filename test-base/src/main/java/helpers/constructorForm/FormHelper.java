//package helpers.constructorForm;
//
//import api.steps.constructor_form.FormRegistry;
//import models.builders.FormBuilder;
//import models.builders.configs.DictionaryConfig;
//import models.builders.configs.ReportConfig;
//import models.constructorForm.*;
//import models.constructorForm.attributes.Attribute;
//import models.dictionary.DictionaryModel;
//import models.dictionary.Element;
//import steps.ShablonObjectSteps;
//
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//import static api.steps.constructor_form.ObjectApiClient.createObjectData;
//
//public class FormHelper {
//
//    private static final FormHelper INSTANCE = new FormHelper();
//    public static FormHelper getInstance() { return INSTANCE; }
//
//    // Дефолтные элементы и атрибуты для тестов
//    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");
//    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(1, "Элемент 1", 1);
//    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(2, "Элемент 2", 2);
//
//    private FormHelper() {}
//
//    // ================= Основной build =================
//    public FormResult build(FormBuilder b) {
//
//        ObjectDto dto = createObject(b.getObjectType());
//        int id = dto.getId();
//        String code = dto.getCode();
//        String name = dto.getName();
//        FormRegistry registry = b.getRegistry();
//
//        if (b.getDictionaryConfig() != null) {
//            return new FormResult(id,
//                    buildDictionary(id, code, name, b.getDictionaryConfig(), registry, b.isCleanup()));
//        }
//
//        if (b.getExternalDictionaryConfig() != null) {
//            return new FormResult(id,
//                    buildExternalDictionary(id, registry, b.isCleanup()));
//        }
//
//        if (b.getReportConfig() != null) {
//            return new FormResult(id,
//                    buildReport(id, code, b.getReportConfig(), registry, b.isCleanup()));
//        }
//
//        throw new IllegalStateException("No config provided for building model");
//    }
//
//    // ================= Internal Builders =================
//
//    private FormSetupResult buildDictionary(int id, String code, String defaultName, DictionaryConfig cfg, FormRegistry registry, boolean cleanup) {
//
//        if (cfg.getAttributes() == null || cfg.getAttributes().isEmpty())
//            throw new IllegalArgumentException("Attributes required for dictionary");
//
//        String name = cfg.getCustomName() != null ? cfg.getCustomName() : defaultName;
//
//        // Создание модели словаря через API
//        createModelDictionaryAttributes(String.valueOf(id), code, name, 200, cfg.getAdditionalAttributes());
//
//        // Регистрируем словарь для очистки
//        if (cleanup && registry != null) {
//            registry.register(id);
//        }
//
//        // Элементы
//        List<Element> elements = cfg.getElements().stream()
//                .map(TestElementData::toElement)
//                .collect(Collectors.toList());
//
//        DictionaryModel model = new DictionaryModel(cfg.getAttributes(), elements);
//
//        return new FormSetupResult(id, model);
//    }
//
//    private ExternalDictionarySetupResult buildExternalDictionary(int id, FormRegistry registry, boolean cleanup) {
//        createExternalDictionary(String.valueOf(id), 200);
//
//        if (cleanup && registry != null) {
//            registry.register(id);
//        }
//
//        return new ExternalDictionarySetupResult(id);
//    }
//
//    private ReportSetupResult buildReport(int id, String code, ReportConfig cfg, FormRegistry registry, boolean cleanup) {
//        createModelReport(String.valueOf(id), code, cfg.getDictionaryId(), cfg.getHttpStatus());
//
//        if (cleanup && registry != null) {
//            registry.register(id);
//        }
//
//        return new ReportSetupResult(id, code);
//    }
//
//    // ================= Реальные методы API =================
//
//    private ObjectDto createObject(ObjectFactory.ObjectType type) {
//        ObjectDto objectData = ObjectFactory.buildFormData(type);
//        return createObjectData(objectData);
//    }
//
//
//    private void createModelDictionaryAttributes(String dictId, String code, String name, int httpStatus, Attribute... additionalAttributes) {
//        ShablonObjectSteps.createModelDictionaryAttributes(dictId, code, name, httpStatus, additionalAttributes);
//    }
//
//    private void createExternalDictionary(String externalDictionaryId, int httpStatus) {
//        ShablonObjectSteps.createExternalDictionary(externalDictionaryId, httpStatus);
//    }
//
//    private void createModelReport(String reportId, String code, int dictionaryId, int httpStatus) {
//        ShablonObjectSteps.createModelReport(reportId, code, dictionaryId, httpStatus);
//    }
//}
