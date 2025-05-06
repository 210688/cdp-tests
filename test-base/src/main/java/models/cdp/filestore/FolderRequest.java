package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FolderRequest {

    @JsonProperty("deltaFolderAttrs")
    private DeltaFolderAttrs deltaFolderAttrs;

    @JsonProperty("newFolderName")
    private String newFolderName;
    public FolderRequest() {
    }

    public FolderRequest setDeltaFolderAttrs(DeltaFolderAttrs deltaFolderAttrs) {
        this.deltaFolderAttrs = deltaFolderAttrs;
        return this;
    }

    public FolderRequest setNewFolderName(String newFolderName) {
        this.newFolderName = newFolderName;
        return this;
    }
    public static class DeltaFolderAttrs {

        @JsonProperty("description")
        private String description;

        @JsonProperty("folderEntityID")
        private String folderEntityID;

        @JsonProperty("folderIsHidden")
        private boolean folderIsHidden;

        @JsonProperty("folderSourceReference")
        private String folderSourceReference;

        @JsonProperty("folderTypeID")
        private String folderTypeID;
        public DeltaFolderAttrs() {

        }

        public DeltaFolderAttrs setDescription(String description) {
            this.description = description;
            return this;
        }

        public DeltaFolderAttrs setFolderEntityID(String folderEntityID) {
            this.folderEntityID = folderEntityID;
            return this;
        }

        public DeltaFolderAttrs setFolderIsHidden(boolean folderIsHidden) {
            this.folderIsHidden = folderIsHidden;
            return this;
        }

        public DeltaFolderAttrs setFolderSourceReference(String folderSourceReference) {
            this.folderSourceReference = folderSourceReference;
            return this;
        }

        public DeltaFolderAttrs setFolderTypeID(String folderTypeID) {
            this.folderTypeID = folderTypeID;
            return this;
        }
    }
}
