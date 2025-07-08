package helpers.filestore;

import lombok.Getter;

import models.cdp.filestore.FileFolderData;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FilestoreEndpoints {

    private static final String VERSION = "/v2";

    public enum Endpoints {
        FILES("/files"),
        FOLDER("/folder"),
        SIGN("/sign");

        private final String path;

        Endpoints(String path) {
            this.path = path;
        }

        public String getPath() {
            return VERSION + path;
        }
    }

    @Getter
    public enum UrlType {
        CREATE_FILE("/createFile", false),
        CREATE_SIGN("/add", false, "fileId", "systemCode", "enhance"),
        CHANGE_FILE_ATTRIBUTES("/changeFileAttributes", false, "fileId", "systemCode"),
        DELETE_FILE("/removeFile", false, "fileId", "systemCode"),
        DUPLICATE_FILE("/duplicateFile", false, "fileId", "systemCode"),
        FIND_FILES_IN_FOLDER_BY_FILE_TYPE("/findFiles", false, "folderId", "docTypeId", "systemCode"),
        FIND_FILES_BY_IDENTIFICATION("/findFiles", false, "systemCode"),
        FIND_FILES_BY_IDENTIFICATOR_FOR_DOC_TYPE_ID("/findFiles", false, "folderId", "docTypeId", "systemCode"),
        FILE_INFO("/fileInfo", false, "fileId", "systemCode"),
        GET_SIGN("", false, "fileId", "signId", "systemCode"),
        GET_FILE_BY_NAME("/fileByName", false, "systemCode"),
        GET_LIST_SIGN_FILE("", false, "fileId", "list", "systemCode"),
        HISTORY_FILE("/allVersionHistory", false, "fileId", "systemCode"),
        HASH_HEX_FILE_FOR_ALGORITHM("/hashhex", false, "fileId", "systemCode"),
        MOVE_FILE("/moveFile", false, "fileId", "folderId", "systemCode"),
        RENAME_ATTRIBUTES("/renameFile", false, "fileId", "systemCode"),
        SAVE_FILE_SIGN("/file", false),
        SAVE_SIGN("/save", false, "fileId", "enhance", "systemCode"),
        SAVE_FILE("", false, "fileId", "systemCode"),
        SEARCH_FILE_FOR_MASK("/folderContent", false, "folderId", "systemCode"),
        ENHANCE_SIGN("/enhance", true, "fileId", "systemCode"),
        VERIFY_SIGN_ALL("/verify", true, "fileId", "systemCode"),
        VIEW_FILE("/view", false, "fileId", "systemCode");


        private final String path;
        private final boolean includeAll;
        private final String[] requiredParams;

        UrlType(String path, boolean includeAll, String... requiredParams) {
            this.path = path;

            this.includeAll = includeAll;
            this.requiredParams = requiredParams;
        }
    }

    public static class UrlGenerator {

        public static String generateFullUrl(Endpoints endpointBase, UrlType urlType, FileFolderData fileAttributes) {
            String baseUrl = endpointBase.getPath();
            String endpointUrl = generateUrl(urlType, fileAttributes);
            return baseUrl + endpointUrl;
        }

        public static String generateUrl(UrlType urlType, FileFolderData fileAttributes) {
            StringBuilder url = new StringBuilder(urlType.getPath());
            Map<String, String> queryParams = new HashMap<>();
            String hash = "fileId";

            for (String param : urlType.getRequiredParams()) {
                String value = getParamValue(param, fileAttributes);
                if (value != null) {
                    if (isPathParam(param)) {
                        url.append("/").append(value);
                        if (param.equals(hash) && fileAttributes.getDigestAlg() != null) {
                            url.append("/").append(fileAttributes.getDigestAlg());
                        }
                    } else {
                        queryParams.put(param, value);
                    }
                }
            }

            if (urlType.includeAll) {
                url.append("/all");
            }

            if (!queryParams.isEmpty()) {
                url.append("?").append(queryParams.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .collect(Collectors.joining("&")));
            }

            return url.toString();
        }

        private static String getParamValue(String param, FileFolderData fileAttributes) {
            return switch (param) {
                case "docTypeId" -> fileAttributes.getDocTypeID();
                case "folderId" -> fileAttributes.getFolderId();
                case "systemCode" -> fileAttributes.getSystemCode();
                case "fileId" -> fileAttributes.getFileId();
                case "signId" -> fileAttributes.getSignId();
                case "list" -> "list";
                case "enhance" -> "false";
                default -> throw new IllegalArgumentException("Неизвестный параметр: " + param);
            };
        }

        private static final Set<String> PATH_PARAMS = Set.of("docTypeId", "folderId", "fileId", "signId", "list");

        private static boolean isPathParam(String param) {
            return PATH_PARAMS.contains(param);
        }
    }
}




