package helpers.constructorForm;

import models.constructorForm.update.Attribute;
import models.constructorForm.update.Filter;
import models.constructorForm.update.MetaObjectSettingsItem;
import models.constructorForm.update.ObjectFormResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataFactory {
    public static ObjectFormResponse.ObjectFormResponseBuilder defaultMainDto(Integer dictId) {
        return ObjectFormResponse.builder()
                .name("")
                .description("")
                .metaObjectSettings(List.of(defaultMetaSettings(dictId).build()));
    }

    public static ObjectFormResponse.ObjectFormResponseBuilder defaultMainDto(String name, String description, Integer dictId) {
        return ObjectFormResponse.builder()
                .name(name)
                .description(description)
                .metaObjectSettings(List.of(defaultMetaSettings(dictId).build()));
    }

    public static MetaObjectSettingsItem.MetaObjectSettingsItemBuilder defaultMetaSettings(Integer dictId) {
        return MetaObjectSettingsItem.builder()
                .filter(defaultFilter().build())
                .includeDictionaryPermissions(true)
                .includeDictionaryElementsPermissions(false)
                .discriminator("DictionaryCreateUpdateSettingsDto")
                .id(dictId)
                .includePermissions(true);
    }

    public static Filter.FilterBuilder defaultFilter() {
        Map<String, Object> conditionType = new HashMap<>();
        conditionType.put("$type", "AllElements");

        return Filter.builder()
                .type("ConditionalDictionaryFilter")
                .conditionType(conditionType)
                .value(null)
                .attribute(defaultAttribute().build());
    }

    public static Attribute.AttributeBuilder defaultAttribute() {
        return Attribute.builder()
                .discriminator("OwnAttributeDefinitionDto")
                .id(1);
    }

    public static Attribute.AttributeBuilder defaultAttribute(Integer attributeId) {
        return Attribute.builder()
                .discriminator("OwnAttributeDefinitionDto")
                .id(attributeId);
    }
}


