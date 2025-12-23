package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SuccessObjectDto {

    private String code;
    private String name;
    private Integer parentId;
    private String objectType;
    private Integer id;
    private Integer objectVersion;
    private String author;
    private String permissions;

    public SuccessObjectDto setCode(String code) {
        this.code = code;
        return this;
    }

    public SuccessObjectDto setName(String name) {
        this.name = name;
        return this;
    }

    public SuccessObjectDto setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public SuccessObjectDto setObjectType(String objectType) {
        this.objectType = objectType;
        return this;
    }

    public SuccessObjectDto setId(Integer id) {
        this.id = id;
        return this;
    }

    public SuccessObjectDto setAuthor(String author) {
        this.author = author;
        return this;
    }

    public SuccessObjectDto setPermissions(String permissions) {
        this.permissions = permissions;
        return this;
    }
}