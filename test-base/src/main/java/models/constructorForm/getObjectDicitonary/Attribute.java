package models.constructorForm.getObjectDicitonary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attribute {
    private int id;
    private Object localizedNames;
    private String code;
    private String description;
    private String dataType;
    private String type;
    private boolean isNullable;
    private boolean hasMultipleValues;
    private boolean isVisible;
    private boolean isReadOnly;
    private String formula;
    private String tableName;
    private Object attributeLink;
    private Object defaultValue;
    private Object defaultValueExpression;
    private Object userAttributePermissions;
    private Object component;
    private Object parentAttributeId;
    private Object locale;
    private boolean isUnique;
    private boolean enableBackValues;
    private Object isHiddenInConstructors;
}