package helpers.constructorForm;

import api.steps.constructorForm2.FormRegistry;
import models.constructorForm.*;
import models.constructorForm.attributes.Attribute;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;

import java.util.List;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static steps.ShablonObjectSteps.*;

/**
 * Вспомогательный класс для создания тестовых форм в конструкторе форм с различными настройками.
 * Реализован через Builder, чтобы не плодить overload-методы.
 */
public final class ModelHelperNew {

    private ModelHelperNew() {}

    /** Атрибуты словаря по умолчанию */
    public static final List<String> DEFAULT_ATTRIBUTES = List.of("ID", "NAME", "ORD");

    /** Элемент словаря по умолчанию 1 */
    public static final TestElementData DEFAULT_ELEMENT_1 = new TestElementData(
            1,
            "Тестовый элемент для проверки заполнения 1",
            1
    );

    /** Элемент словаря по умолчанию 2 */
    public static final TestElementData DEFAULT_ELEMENT_2 = new TestElementData(
            2,
            "Тестовый элемент для проверки заполнения 2",
            2
    );

    // =========================================================================
    // ENTRY POINTS (Builder API)
    // =========================================================================

    public static DictionaryBuilder dictionary(ObjectType objectType) {
        return new DictionaryBuilder(objectType);
    }

    public static ExternalDictionaryBuilder externalDictionary(ObjectType objectType) {
        return new ExternalDictionaryBuilder(objectType);
    }

    public static ReportBuilder report(ObjectType reportType) {
        return new ReportBuilder(reportType);
    }

    public static IndicatorBuilder indicator(ObjectType indicatorType) {
        return new IndicatorBuilder(indicatorType);
    }

    // =========================================================================
    // BUILDERS
    // =========================================================================

    public static final class DictionaryBuilder {
        private final ObjectType objectType;

        private FormRegistry registry;                  // если задан — register для очистки
        private List<TestElementData> elementsData;     // null -> default
        private List<String> attributes;                // null -> default
        private String dictionaryName;                  // null -> имя из dto
        private Attribute[] additionalAttributes;       // null -> пусто
        private int timeout = 200;

        private DictionaryBuilder(ObjectType objectType) {
            this.objectType = requireNonNull(objectType, "objectType");
        }

        /** Зарегистрировать созданный объект в FormRegistry (для последующей очистки) */
        public DictionaryBuilder registerIn(FormRegistry formRegistry) {
            this.registry = requireNonNull(formRegistry, "formRegistry");
            return this;
        }

        /** Использовать элементы по умолчанию */
        public DictionaryBuilder withDefaultElements() {
            this.elementsData = List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2);
            return this;
        }

        /** Задать кастомные элементы */
        public DictionaryBuilder withElements(List<TestElementData> elementsData) {
            this.elementsData = requireNonNull(elementsData, "elementsData");
            return this;
        }

        /** Использовать атрибуты по умолчанию */
        public DictionaryBuilder withDefaultAttributes() {
            this.attributes = DEFAULT_ATTRIBUTES;
            return this;
        }

        /** Задать атрибуты */
        public DictionaryBuilder withAttributes(List<String> attributes) {
            this.attributes = requireNonNull(attributes, "attributes");
            return this;
        }

        /** Переопределить имя словаря (по умолчанию берётся из dto) */
        public DictionaryBuilder withName(String dictionaryName) {
            this.dictionaryName = requireNonNull(dictionaryName, "dictionaryName");
            return this;
        }

        /** Дополнительные атрибуты (можно не вызывать — тогда будет пусто) */
        public DictionaryBuilder withAdditionalAttributes(Attribute... additionalAttributes) {
            this.additionalAttributes = (additionalAttributes != null) ? additionalAttributes : new Attribute[0];
            return this;
        }

        public DictionaryBuilder withTimeout(int timeout) {
            if (timeout <= 0) throw new IllegalArgumentException("timeout must be > 0");
            this.timeout = timeout;
            return this;
        }

        public FormSetupResult create() {
            List<TestElementData> finalElements = (elementsData != null)
                    ? elementsData
                    : List.of(DEFAULT_ELEMENT_1, DEFAULT_ELEMENT_2);

            List<String> finalAttributes = (attributes != null)
                    ? attributes
                    : DEFAULT_ATTRIBUTES;

            Attribute[] finalAdditionalAttrs = (additionalAttributes != null)
                    ? additionalAttributes
                    : new Attribute[0];

            validateNonEmpty(finalAttributes, "attributes");
            validateNonEmpty(finalElements, "elementsData");

            SuccessObjectDto dto = createObject(objectType);
            int dictionaryId = dto.getId();

            if (registry != null) {
                registry.register(dictionaryId);
            }

            String code = dto.getCode();
            String name = (dictionaryName != null) ? dictionaryName : dto.getName();

            createModelDictionaryAttributes(String.valueOf(dictionaryId), code, name, timeout, finalAdditionalAttrs);

            List<Element> elements = finalElements.stream()
                    .map(TestElementData::toElement)
                    .toList();

            DictionaryModel model = new DictionaryModel(finalAttributes, elements);
            return new FormSetupResult(dictionaryId, model);
        }
    }

    public static final class ExternalDictionaryBuilder {
        private final ObjectType objectType;

        private FormRegistry registry;
        private int timeout = 200;

        private ExternalDictionaryBuilder(ObjectType objectType) {
            this.objectType = requireNonNull(objectType, "objectType");
        }

        public ExternalDictionaryBuilder registerIn(FormRegistry formRegistry) {
            this.registry = requireNonNull(formRegistry, "formRegistry");
            return this;
        }

        public ExternalDictionaryBuilder withTimeout(int timeout) {
            if (timeout <= 0) throw new IllegalArgumentException("timeout must be > 0");
            this.timeout = timeout;
            return this;
        }

        public ExternalDictionarySetupResult create() {
            SuccessObjectDto dto = createObject(objectType);
            int dictionaryId = dto.getId();

            if (registry != null) {
                registry.register(dictionaryId);
            }

            // твой существующий шаг
            createExternalDictionary(String.valueOf(dictionaryId), timeout);
            return new ExternalDictionarySetupResult(dictionaryId);
        }
    }

    public static final class ReportBuilder {
        private final ObjectType reportType;

        private FormRegistry registry;
        private Integer dictionaryId; // обязателен
        private int timeout = 200;

        private ReportBuilder(ObjectType reportType) {
            this.reportType = requireNonNull(reportType, "reportType");
        }

        public ReportBuilder registerIn(FormRegistry formRegistry) {
            this.registry = requireNonNull(formRegistry, "formRegistry");
            return this;
        }

        /** Привязать отчёт к словарю (обязательно) */
        public ReportBuilder forDictionary(int dictionaryId) {
            if (dictionaryId <= 0) throw new IllegalArgumentException("dictionaryId must be > 0");
            this.dictionaryId = dictionaryId;
            return this;
        }

        public ReportBuilder withTimeout(int timeout) {
            if (timeout <= 0) throw new IllegalArgumentException("timeout must be > 0");
            this.timeout = timeout;
            return this;
        }

        public ReportSetupResult create() {
            if (dictionaryId == null) {
                throw new IllegalStateException("dictionaryId is required. Call forDictionary(dictionaryId).");
            }

            SuccessObjectDto dto = createObject(reportType);
            int reportId = dto.getId();

            if (registry != null) {
                registry.register(reportId);
            }

            // твой существующий шаг
            createModelReport(String.valueOf(reportId), dto.getCode(), dictionaryId, timeout);

            return new ReportSetupResult(reportId, dto.getCode());
        }
    }

    public static final class IndicatorBuilder {
        private final ObjectType indicatorType;

        private FormRegistry registry;

        private IndicatorBuilder(ObjectType indicatorType) {
            this.indicatorType = requireNonNull(indicatorType, "indicatorType");
        }

        public IndicatorBuilder registerIn(FormRegistry formRegistry) {
            this.registry = requireNonNull(formRegistry, "formRegistry");
            return this;
        }

        /** Возвращаю dto, чтобы можно было использовать id/code при необходимости */
        public SuccessObjectDto create() {
            SuccessObjectDto dto = createObject(indicatorType);
            if (registry != null) {
                registry.register(dto.getId());
            }
            return dto;
        }
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private static <T> T requireNonNull(T value, String name) {
        if (value == null) throw new IllegalArgumentException(name + " must not be null");
        return value;
    }

    private static <T> void validateNonEmpty(List<T> list, String name) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be null or empty");
        }
    }
}