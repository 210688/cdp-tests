package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FolderData {

    public Attrs attrs;
    public String folderName;
    public String parentFolderId;
    private String path;
    private String id;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Attrs {
        public String description;
        public String folderEntityID;
        public boolean folderIsHidden;
        public String folderSourceReference;
        public String folderTypeID;


        @JsonIgnoreProperties(ignoreUnknown = true)
        public Attrs(String description, String folderEntityID, boolean folderIsHidden,
                     String folderSourceReference, String folderTypeID) {
            this.description = description;
            this.folderEntityID = folderEntityID;
            this.folderIsHidden = folderIsHidden;
            this.folderSourceReference = folderSourceReference;
            this.folderTypeID = folderTypeID;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public FolderData(Attrs attrs, String folderName, String parentFolderId) {
        this.attrs = attrs;
        this.folderName = folderName;
        this.parentFolderId = parentFolderId;
    }
}
