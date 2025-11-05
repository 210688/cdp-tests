package utils.constructorFormUtils;

import models.constructorForm.attributes.Attribute;

public class AttributeUtils {
    public static final Attribute FILE = createAttr("Файл", "FILE", "FileLink");

        public static Attribute createAttr(String name, String code, String dataType) {
            Attribute attr = new Attribute();
            attr.setName(name);
            attr.setCode(code);
            attr.setDataType(dataType);
            return attr;
        }
    }

