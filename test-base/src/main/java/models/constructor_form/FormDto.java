package models.constructor_form;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FormDto {

    private String code;
    private String name;
    private Integer parentId;
    private String objectType;
    private Integer id;

    public FormDto setCode(String code) {
        this.code = code;
        return this;
    }

    public FormDto setName(String name) {
        this.name = name;
        return this;
    }

    public FormDto setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public FormDto setObjectType(String objectType) {
        this.objectType = objectType;
        return this;
    }

    public FormDto setId(Integer id) {
        this.id = id;
        return this;
    }
}