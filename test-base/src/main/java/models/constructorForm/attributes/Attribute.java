package models.constructorForm.attributes;

import lombok.Data;

    @Data
    public class Attribute {
        private Integer id;
        private String name;
        private String code;
        private String dataType;
        private String type;
        private Boolean isNullable;
        private Boolean hasMultipleValues;
        private Boolean isVisible;
        private Boolean isReadOnly;
        private Object defaultValue;
        private String description;
        private String tableName;
        private Object defaultValueExpression;
        private Object component;
        private Integer parentAttributeId;
        private String locale;
        private Boolean isUnique;
        private Boolean enableBackValues;
    }
