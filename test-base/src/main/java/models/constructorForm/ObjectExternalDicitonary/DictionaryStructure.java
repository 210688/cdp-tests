package models.constructorForm.ObjectExternalDicitonary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DictionaryStructure {
    private int id;
    private String name;
    private String code;
    private String description;
    private String type;
    private String tableName;
    private String sequenceName;
    private int databaseId;
    private List<Attribute> attributes;
    private List<Object> indexes;
}