package data.endpoints;

import lombok.Getter;

@Getter
public enum FilestoreEndpoint {

    FILESTORE_V2_FOLDER_SYSTEM_CODE("filestore/v2/folder/systemCode/"),
    FILESTORE_V2_FILES_SYSTEM_CODE("filestore/v2/files/systemCode/"),
    FILESTORE_V2_ZIP_ZIP_FILES("filestore/v2/zip/zipFiles/"),
    FILESTORE_V2_FOLDER_CREATE_FOLDER("filestore/v2/folder/createFolder"),
    FILESTORE_V2_FOLDER_FOLDER_BY("filestore/v2/folder/folderByName"),
    FILESTORE_V1_ZIP_ZIP_SIGNED("filestore/v1/zip/zipSignedFileSplit"),
    FILESTORE_V1_ZIP_ZIP_SIGNED_FILE("filestore/v1/zip/zipSignedFile"),
    FILESTORE_V2_FOLDER_CREATE("filestore/v2/folder/createFolder"),

    FILESTORE_V2_SIGN_ADD("filestore/v2/sign/add/"),
    FILESTORE_V2_FOLDER_REMOVE_FOLDER("filestore/v2/folder/removeFolder/"),
    FILESTORE_V2_ZIP_ZIP_FOLDER_ASYNC("filestore/v2/zip/zipFolder/async"),
    FILESTORE_V2_ZIP_ZIP_PROCESS_INFO("filestore/v2/zip/zipProcessInfo/"),
    FILESTORE_V2_SIGN_DELETE("filestore/v2/sign/delete"),
    FILESTORE_V2_SIGN_VERIFY("filestore/v2/sign/verify/"),
    FILESTORE_V2_FOLDER_RENAME_FOLDER("filestore/v2/folder/renameFolder/"),
    FILESTORE_V1_ZIP_ZIP_PROCESS("filestore/v1/zip/zip/process/"),
    FILESTORE_V2_FOLDER_FOLDER_CONTENT("filestore/v2/folder/folderContent"),
    FILESTORE_V2_FOLDER_FOLDER_INFO("filestore/v2/folder/folderInfo/"),
    FILESTORE_V2_FILES("filestore/v2/files/"),
    FILESTORE_V2_SIGN("filestore/v2/sign/"),
    FILESTORE_V2_FOLDER_FOLDER_EXISTS("filestore/v2/folder/folderExists/"),
    FILESTORE_V2_FILES_FILE_EXISTS("filestore/v2/files/fileExists/"),
    FILESTORE_V2_FOLDER_MOVE_FOLDER("filestore/v2/folder/moveFolder/"),
    FILESTORE_V2_FOLDER_REMOVE("filestore/v2/folder/removeFolder/"),
    FILESTORE_V2_FILES_PARENT_FOLDER("filestore/v2/files/parentFolder/"),
    FILESTORE_V2_SIGN_ALL("filestore/v2/sign/"),
    FILESTORE_V2_FOLDER("filestore/v2/folder/changeFolderAttributes/"),
    FILESTORE_ENDPOINT("filestore");

    private final String url;

    FilestoreEndpoint(String url) {
        this.url = url;
    }
}
