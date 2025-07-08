package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FolderDto {

    private String code;
    private String author;
    private String name;
    private String objectType;
    private Integer id;
    private Integer parentId;

  public FolderDto setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public FolderDto setCode(String code) {
        this.code = code;
        return this;
    }

    public FolderDto setAuthor(String author) {
        this.author = author;
        return this;
    }

    public FolderDto setName(String name) {
        this.name = name;
        return this;
    }

    public FolderDto setObjectType(String objectType) {
        this.objectType = objectType;
        return this;
    }
}