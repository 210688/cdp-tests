package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FolderAttributes {
    @JsonProperty("attrs")
    private Attrs attrs;
    @JsonProperty("errorIfAlreadyExists")
    private boolean errorIfAlreadyExists;
    @JsonProperty("path")
    private String path;

    public FolderAttributes setAttrs(Attrs attrs) {
        this.attrs = attrs;
        return this;
    }

    public FolderAttributes setErrorIfAlreadyExists(boolean errorIfAlreadyExists) {
        this.errorIfAlreadyExists = errorIfAlreadyExists;
        return this;
    }

    public FolderAttributes setPath(String path) {
        this.path = path;
        return this;
    }

    @Getter
    public static class Attrs {
        @JsonProperty("description")
        private String description;
        @JsonProperty("folderIsHidden")
        private boolean folderIsHidden;
        @JsonProperty("folderTypeID")
        private String folderTypeID;

        public Attrs setDescription(String description) {
            this.description = description;
            return this;
        }

        public Attrs setFolderIsHidden(boolean folderIsHidden) {
            this.folderIsHidden = folderIsHidden;
            return this;
        }

        public Attrs setFolderTypeID(String folderTypeID) {
            this.folderTypeID = folderTypeID;
            return this;
        }
    }
}