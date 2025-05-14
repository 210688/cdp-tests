package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor // Добавьте этот аннотацию для создания конструктора по умолчанию
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FolderResponse {
    private String id;
    private String parentId;
    private String path;
    private String name;
    private Attributes attrs;


    public FolderResponse(String id, String parentId, String path, String name, Attributes attrs) {
        this.id = id;
        this.parentId = parentId;
        this.path = path;
        this.name = name;
        this.attrs = attrs;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    public static class Attributes {
        private String folderTypeID;
        private String folderEntityID;
        private String description;
        private boolean folderIsHidden;


        public Attributes(String folderTypeID, String folderEntityID, String description, boolean folderIsHidden) {
            this.folderTypeID = folderTypeID;
            this.folderEntityID = folderEntityID;
            this.description = description;
            this.folderIsHidden = folderIsHidden;
        }
    }
}
