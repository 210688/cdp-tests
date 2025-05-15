package helpers.filestore;

import models.cdp.filestore.FileFolderData;

import static java.lang.String.format;

public class FilestoreGenerateEndpoints {

    private static final String BASE_URL = "/v2";
    private static final String SYSTEM_CODE = "?systemCode=%s";

    public enum Endpoint {
        FILES("/files"),
        FOLDER("/folder"),
        SIGN("/sign");

        private final String path;

        Endpoint(String path) {
            this.path = path;
        }

        public String getPath() {
            return BASE_URL + path;
        }
    }

    private static String addSystemCode(String url, String systemCode) {
        return format(url + SYSTEM_CODE, systemCode);
    }

    public static String generateUrlCreateFileWithParams(FileFolderData fileFolderData) {
        String url = format("%s/createFile?docTypeID=%s&folderId=%s",
                Endpoint.FILES.getPath(),
                fileFolderData.getDocTypeID(),
                fileFolderData.getFolderId());
        return addSystemCode(url, fileFolderData.getSystemCode());
    }


    public static String generateUrlViewFileWithParams(FileFolderData fileAttributes) {
        String url = format("%s/view%s",
                Endpoint.FILES.getPath(),
                fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlFindFilesWithParams(FileFolderData fileAttributes) {
        String url = format("%s/findFiles/%s/%s",
                Endpoint.FILES.getPath(),
                fileAttributes.getFolderId(),
                fileAttributes.getDocTypeID());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }


    public static String generateUrlDownloadFile(FileFolderData fileAttributes) {
    String url = format("%s/%s",
        Endpoint.FILES.getPath(),
        fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlDownloadSign(FileFolderData fileAttributes) {
        String url = format("%s/%s/%s",
                Endpoint.SIGN.getPath(),
                fileAttributes.getFileId(),
                fileAttributes.getSignId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlNameFileInFolder(FileFolderData fileAttributes) {
        String url = format("%s/fileByName", Endpoint.FILES.getPath());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlCopyFileInFolder(FileFolderData fileAttributes) {
        String url = format("%s/copyFile/%s/%s",
        Endpoint.FILES.getPath(),
        fileAttributes.getFileId(),
        fileAttributes.getFolderId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlFileInfo(FileFolderData fileAttributes) {
        String url = format("%s/fileInfo/%s",
        Endpoint.FILES.getPath(),
        fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlSignTech(FileFolderData fileAttributes) {
        String url = format("%s/tech/%s",
                Endpoint.SIGN.getPath(),
                fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlSignVerify(FileFolderData fileAttributes) {
        String url = format("%s/verify/%s/all",
                Endpoint.SIGN.getPath(),
                fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlDeleteAllSignatureFile(FileFolderData fileAttributes) {
        String url = format("%s/delete/%s/all",
                Endpoint.SIGN.getPath(),
                fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }


    public static String generateUrlGetListSign(FileFolderData fileAttributes) {
        String url = format("%s/%s/list",
                Endpoint.SIGN.getPath(),
                fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlCreateSign(FileFolderData fileAttributes) {
        String url = format("%s/add/%s?enhance=true&",
        Endpoint.SIGN.getPath(),
        fileAttributes.getFileId());
        return addSystemCode(url, fileAttributes.getSystemCode());

/*        return "/v2/sign/add/" + fileAttributes.getFileId() +
                "?enhance=true" + "&systemCode=" + fileAttributes.getSystemCode();*/
    }

    public static String generateUrlCreateFolder(FileFolderData fileAttributes) {
        String url = format("%s/createSubfolder",
                Endpoint.FOLDER.getPath());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlCreateFile(FileFolderData fileAttributes) {
        String url = format("%s/createFile?docTypeID=%s&folderId=%s",
                Endpoint.FILES.getPath(),
                fileAttributes.getDocTypeID(),
                fileAttributes.getFolderId());
        return addSystemCode(url, fileAttributes.getSystemCode());
    }

    public static String generateUrlDeleteFolder(FileFolderData fileAttributes) {
        return "/v2/folder/removeFolder" +
                "/" + fileAttributes.getFolderId() +
                "?errorIfNotEmpty=false" +
                "&systemCode=" + fileAttributes.getSystemCode();
    }

    public static String generateUrlUpdateFile(FileFolderData fileAttributes) {
        return "/v2/files/createOrUpdateFile?docTypeID=" + fileAttributes.getDocTypeID() +
                "&folderId=" + fileAttributes.getFolderId() +
                "&systemCode=" + fileAttributes.getSystemCode();
    }

    public static String generateUrlAllHistoryFile(FileFolderData fileAttributes) {
        return "/v2/files/allVersionHistory/" + fileAttributes.getFileId() +
                "?systemCode=" + fileAttributes.getSystemCode();
    }

    public static String generateUrlSearchFileForIdentificator(FileFolderData fileAttributes) {
        return "/v2/files/findFiles" + "?systemCode=" + fileAttributes.getSystemCode();
    }
}

