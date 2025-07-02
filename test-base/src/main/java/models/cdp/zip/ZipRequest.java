package models.cdp.zip;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZipRequest {

    public void setFileIds(List<String> fileIds) {
    }
    public void setZipDestination(ZipDestination zipDestination) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ZipDestination {
        public ZipDestination setSplitArchive(boolean splitArchive) {
            this.splitArchive = splitArchive;
            return this;
        }

        public ZipDestination setZipFileDocEntityID(String zipFileDocEntityID) {
            this.zipFileDocEntityID = zipFileDocEntityID;
            return this;
        }

        public ZipDestination setZipFileDocTypeID(String zipFileDocTypeID) {
            this.zipFileDocTypeID = zipFileDocTypeID;
            return this;
        }

        public ZipDestination setZipFileFolderId(String zipFileFolderId) {
            this.zipFileFolderId = zipFileFolderId;
            return this;
        }

        public ZipDestination setZipFileNameWithoutExt(String zipFileNameWithoutExt) {
            this.zipFileNameWithoutExt = zipFileNameWithoutExt;
            return this;
        }

        private boolean splitArchive;
        private String zipFileDocEntityID;
        private String zipFileDocTypeID;
        private String zipFileFolderId;
        private String zipFileNameWithoutExt;
    }
}