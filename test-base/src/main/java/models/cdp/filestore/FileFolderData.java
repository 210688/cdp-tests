package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FileFolderData {
    private String docTypeID;
    private String folderId;
    private String systemCode;
    private String fileId;
    private String signId;
    private String digestAlg ;
    private String id ;

    public FileFolderData setSignId(String signId) {
        this.signId = signId;
        return this;
    }

    public FileFolderData setDocTypeID(String docTypeID) {
        this.docTypeID = docTypeID;
        return this;
    }

    public FileFolderData setFolderId(String folderId) {
        this.folderId = folderId;
        return this;
    }

    public FileFolderData setFileId(String fileId) {
        this.fileId = fileId;
        return this;
    }

    public FileFolderData setSystemCode(String systemCode) {
        this.systemCode = systemCode;
        return this;
    }

    public FileFolderData setDigestAlg(String digestAlg) {
        this.digestAlg = digestAlg;
        return this;
    }
}
