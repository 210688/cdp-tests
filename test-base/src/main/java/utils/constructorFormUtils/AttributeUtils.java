package utils.constructorFormUtils;

import models.constructorForm.attributes.Attribute;

public class AttributeUtils {
    public static final Attribute FILE = createAttr(20, "Файл", "FILE", "FileLink");
    public static final Attribute BOOLEAN = createAttr(21, "Логический флаг", "BOOLEAN", "Boolean");
    public static final Attribute LONG_TEXT = createAttr(22, "Длинный текст", "LONG_TEXT", "Clob");
    public static final Attribute INTEGER = createAttr(23, "Целое число", "INTEGER", "Integer");
    public static final Attribute LONG = createAttr(24, "Длинное Целое число", "LONG", "Long");
    public static final Attribute REAL_NUMBER = createAttr(25, "Вещественное число", "REAL_NUMBER", "Double");
    public static final Attribute DATE = createAttr(26, "Дата", "DATE", "DateTime");
    public static final Attribute JSON = createAttr(27, "Джейсон", "JSON", "Json");
    public static final Attribute GUID = createAttr(28, "Гуид", "GUID", "Guid");

    // -------------------------------------------
    // БАЗОВЫЙ АТТРИБУТ
    // -------------------------------------------
    public static Attribute createAttr(
            Integer id,
            String name,
            String code,
            String dataType
    ) {
        Attribute attr = new Attribute();
        attr.setId(id);
        attr.setName(name);
        attr.setCode(code);
        attr.setDataType(dataType);
        return attr;
    }

    // -------------------------------------------
    // LINKED-АТТРИБУТ
    // -------------------------------------------
    public static Attribute createLinkedAttr(Integer id, String name, String code, String dataType, Integer dictId) {
        Attribute attr = createAttr(id, name, code, dataType);
        attr.setType("Linked");

        Attribute link = new Attribute();
        link.setName("Справочник связанный");
        link.setLinkedDictionaryId(dictId);
        link.setLinkedAttributeId(1);
        link.setLinkedAttributeNameId(2);

        attr.setAttributeLink(link);
        return attr;
    }

    public static Attribute LINK(Integer dictId) {
        return createLinkedAttr(22, "Линк", "SINGLE", "Integer", dictId);
    }
}









