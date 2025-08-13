package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjectDto {

    private String code;
    private String name;
    private Integer parentId;
    private String objectType;
    private Integer id;
    private Integer objectVersion;
    private String author;
    private String permissions;


    public ObjectDto setCode(String code) {
        this.code = code;
        return this;
    }

    public ObjectDto setName(String name) {
        this.name = name;
        return this;
    }

    public ObjectDto setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public ObjectDto setObjectType(String objectType) {
        this.objectType = objectType;
        return this;
    }

    public ObjectDto setId(Integer id) {
        this.id = id;
        return this;
    }

    public ObjectDto setAuthor(String author) {
        this.author = author;
        return this;
    }

    public ObjectDto setPermissions(String permissions) {
        this.permissions = permissions;
        return this;
    }
}