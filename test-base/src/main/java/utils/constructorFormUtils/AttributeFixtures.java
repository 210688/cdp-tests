package utils.constructorFormUtils;

import models.constructorForm.attributes.Attribute;

public final class AttributeFixtures {
    private AttributeFixtures() {}

    private static final String TYPE_LINKED = "Linked";
    private static final String AUTHOR = "Author";
    private static final int LINKED_ATTR_ID = 1;
    private static final int LINKED_ATTR_NAME_ID = 2;

    public static Attribute file() {
        return base()
                .id(20)
                .name("Файл")
                .code("FILE")
                .dataType("FileLink")
                .build();
    }

    public static Attribute bool() {
        return base()
                .id(21)
                .name("Логический флаг")
                .code("BOOLEAN")
                .dataType("Boolean")
                .build();
    }

    public static Attribute author() {
        return base()
                .id(22)
                .name("Автор элемента")
                .code("AUTHOR")
                .dataType("String")
                .type(AUTHOR)
                .build();
    }

    public static Attribute link(Integer dictId) {
        Attribute linkMeta = Attribute.builder()
                .name("Справочник связанный")
                .linkedDictionaryId(dictId)
                .linkedAttributeId(LINKED_ATTR_ID)
                .linkedAttributeNameId(LINKED_ATTR_NAME_ID)
                .build();

        return base()
                .id(22)
                .name("Линк")
                .code("SINGLE")
                .dataType("Integer")
                .type(TYPE_LINKED)
                .attributeLink(linkMeta)
                .build();
    }

    private static Attribute.AttributeBuilder base() {
        return Attribute.builder()
                .isNullable(true)
                .hasMultipleValues(false)
                .isVisible(true)
                .isReadOnly(false);
    }
}









