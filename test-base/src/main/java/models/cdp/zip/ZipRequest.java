package models.cdp.zip;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZipRequest {

    private List<String> fileIds;
    private ZipDestination zipDestination;

    public List<String> getFileIds() {
        return fileIds;
    }

    public void setFileIds(List<String> fileIds) {
        this.fileIds = fileIds;
    }

    public ZipDestination getZipDestination() {
        return zipDestination;
    }

    public void setZipDestination(ZipDestination zipDestination) {
        this.zipDestination = zipDestination;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ZipDestination {
        private boolean splitArchive;
        private String zipFileDocEntityID;
        private String zipFileDocTypeID;
        private String zipFileFolderId;
        private String zipFileNameWithoutExt;

        public boolean isSplitArchive() {
            return splitArchive;
        }

        public ZipDestination setSplitArchive(boolean splitArchive) {
            this.splitArchive = splitArchive;
            return this;
        }

        public String getZipFileDocEntityID() {
            return zipFileDocEntityID;
        }

        public ZipDestination setZipFileDocEntityID(String zipFileDocEntityID) {
            this.zipFileDocEntityID = zipFileDocEntityID;
            return this;
        }

        public String getZipFileDocTypeID() {
            return zipFileDocTypeID;
        }

        public ZipDestination setZipFileDocTypeID(String zipFileDocTypeID) {
            this.zipFileDocTypeID = zipFileDocTypeID;
            return this;
        }

        public String getZipFileFolderId() {
            return zipFileFolderId;
        }

        public ZipDestination setZipFileFolderId(String zipFileFolderId) {
            this.zipFileFolderId = zipFileFolderId;
            return this;
        }

        public String getZipFileNameWithoutExt() {
            return zipFileNameWithoutExt;
        }

        public ZipDestination setZipFileNameWithoutExt(String zipFileNameWithoutExt) {
            this.zipFileNameWithoutExt = zipFileNameWithoutExt;
            return this;
        }
    }
}
