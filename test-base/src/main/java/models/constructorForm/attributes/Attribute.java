package models.constructorForm.attributes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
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
    private Integer linkedDictionaryId;
    private Integer linkedAttributeId;
    private Integer linkedAttributeNameId;
    private Attribute attributeLink;

}
