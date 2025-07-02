package models.cdp.zip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZipRequest {

    private List<String> fileIds;
    private ZipDestination zipDestination;

    public void setFileIds(List<String> fileIds) {
        this.fileIds = fileIds;
    }

    public void setZipDestination(ZipDestination zipDestination) {
        this.zipDestination = zipDestination;
    }

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ZipDestination {
        private boolean splitArchive;
        private String zipFileDocEntityID;
        private String zipFileDocTypeID;
        private String zipFileFolderId;
        private String zipFileNameWithoutExt;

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
    }
}
