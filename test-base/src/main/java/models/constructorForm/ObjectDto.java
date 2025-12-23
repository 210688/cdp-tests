package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import models.constructorForm.error.ErrorResponseDto;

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
    private InnerException InnerException;

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InnerException {
        private String Message;
        private Data Data;
        private InnerException InnerException; // вложенный InnerException
    }

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Data {
        private String MessageText;
    }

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