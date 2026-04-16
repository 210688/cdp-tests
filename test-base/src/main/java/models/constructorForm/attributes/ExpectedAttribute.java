package models.constructorForm.attributes;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ExpectedAttribute {

    int id;
    String name;
    String code;
    String dataType;
    String type;

    Boolean isNullable;
    Boolean isVisible;
    Boolean isReadOnly;
    Boolean isUnique;
}