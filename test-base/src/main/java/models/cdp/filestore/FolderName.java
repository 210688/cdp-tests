package models.cdp.filestore;

public class FolderName {

    public String folderName;
    public String parentFolderId;

    public FolderName setFolderName(String folderName) {
        this.folderName = folderName;
        return this;
    }

    public FolderName setParentFolderId(String parentFolderId) {
        this.parentFolderId = parentFolderId;
        return this;
    }


}
