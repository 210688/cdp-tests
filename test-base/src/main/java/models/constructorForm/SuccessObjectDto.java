package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SuccessObjectDto {


    private String guid;
    private String objectType;
    private Integer objectVersion;
    private String author;
    private String description;
    private String permissions;
    private Integer parentId;
    private String code;
    private Integer id;
    private String name;
    private String createDate;
    private String changeDate;

    public SuccessObjectDto setCode(String code) {
        this.code = code;
        return this;
    }

    public SuccessObjectDto setDescription(String description) {
        this.description = description;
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