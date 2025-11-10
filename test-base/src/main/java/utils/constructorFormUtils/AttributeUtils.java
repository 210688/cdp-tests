package utils.constructorFormUtils;

import models.constructorForm.attributes.Attribute;

public class AttributeUtils {
    public static final Attribute FILE = createAttr(20,"Файл", "FILE", "FileLink");
    public static final Attribute BOOLEAN = createAttr(21,"Логический флаг", "BOOLEAN", "Boolean");

        public static Attribute createAttr(Integer id, String name, String code, String dataType) {
            Attribute attr = new Attribute();
            attr.setId(id);
            attr.setName(name);
            attr.setCode(code);
            attr.setDataType(dataType);
            return attr;
        }
    }