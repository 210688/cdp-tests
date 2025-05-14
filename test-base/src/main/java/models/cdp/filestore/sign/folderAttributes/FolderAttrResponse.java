package models.cdp.filestore.sign.folderAttributes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FolderAttrResponse{

    @JsonProperty("path")
    private String path;

    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private String id;

    @JsonProperty("parentId")
    private String parentId;

    @JsonProperty("attrs")
    private Attrs attrs;

    public FolderAttrResponse setPath(String path) {
        this.path = path;
        return this;
    }

    public FolderAttrResponse setName(String name) {
        this.name = name;
        return this;
    }

    public FolderAttrResponse setId(String id) {
        this.id = id;
        return this;
    }

    public FolderAttrResponse setParentId(String parentId) {
        this.parentId = parentId;
        return this;
    }

    public FolderAttrResponse setAttrs(Attrs attrs) {
        this.attrs = attrs;
        return this;
    }
}