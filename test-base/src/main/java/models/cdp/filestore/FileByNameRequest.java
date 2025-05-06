package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FileByNameRequest {

    @JsonProperty("fileName")
    private String fileName;
    @JsonProperty("parentFolderId")
    private String parentFolderId;
    @JsonProperty("folderId")
    private String folderId;

    public FileByNameRequest setFileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    public FileByNameRequest setParentFolderId(String parentFolderId) {
        this.parentFolderId = parentFolderId;
        return this;
    }

    public FileByNameRequest setFolderId(String folderId) {
        this.folderId = folderId;
        return this;
    }
}