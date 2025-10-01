package models.constructorForm.attributes;

import lombok.Data;

import java.util.List;

@Data
public class EntitySchema {
    private List<Attribute> attributes;
    private List<Object> indexes;
    // добавить другие поля если нужно
    private String name;
    private String description;
    private String code;
}
