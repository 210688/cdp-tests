package models.cdp.lcs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjectCreator {

    private String code;
    private String author;
    private String name;
    private String objectType;
    private Integer id;
    private Integer parentId;

    public ObjectCreator setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public ObjectCreator setCode(String code) {
        this.code = code;
        return this;
    }

    public ObjectCreator setAuthor(String author) {
        this.author = author;
        return this;
    }

    public ObjectCreator setName(String name) {
        this.name = name;
        return this;
    }

    public ObjectCreator setObjectType(String objectType) {
        this.objectType = objectType;
        return this;
    }


}



