package models.cdp.ched;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DownloadAsyncRoot {

    @JsonProperty("id")
    private String id;

    @JsonProperty("downloadAsync")
    private DownloadAsync downloadAsync;

    public String getId() {
        return id;
    }

    public DownloadAsync getDownloadAsync() {
        return downloadAsync;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DownloadAsync {

        @JsonProperty("documentID")
        private String documentID;

        @JsonProperty("download")
        private Download download;

        @JsonProperty("result")
        private Result result;

        public String getDocumentID() {
            return documentID;
        }

        public Download getDownload() {
            return download;
        }

        public Result getResult() {
            return result;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Download {

        @JsonProperty("docHeader")
        private DocHeader docHeader;

        @JsonProperty("filesDownload")
        private FilesDownload filesDownload;

        public DocHeader getDocHeader() {
            return docHeader;
        }

        public FilesDownload getFilesDownload() {
            return filesDownload;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocHeader {

        @JsonProperty("system")
        private String system;

        @JsonProperty("dateRequest")
        private String dateRequest;

        public String getSystem() {
            return system;
        }

        public String getDateRequest() {
            return dateRequest;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FilesDownload {

        @JsonProperty("store")
        private String store;

        @JsonProperty("file")
        private List<FileItem> file;

        @JsonProperty("folderId")
        private String folderId;

        public String getStore() {
            return store;
        }

        public List<FileItem> getFile() {
            return file;
        }

        public String getFolderId() {
            return folderId;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FileItem {

        @JsonProperty("fileId")
        private String fileId;

        @JsonProperty("chedDocumentClass")
        private String chedDocumentClass;

        @JsonProperty("asgufCode")
        private String asgufCode;

        @JsonProperty("externalId")
        private String externalId;

        public String getFileId() {
            return fileId;
        }

        public String getChedDocumentClass() {
            return chedDocumentClass;
        }

        public String getAsgufCode() {
            return asgufCode;
        }

        public String getExternalId() {
            return externalId;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Result {

        @JsonProperty("status")
        private Status status;

        @JsonProperty("files")
        private Files files;

        public Status getStatus() {
            return status;
        }

        public Files getFiles() {
            return files;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {

        @JsonProperty("status")
        private String status;

        public String getStatus() {
            return status;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Files {

        @JsonProperty("filesResult")
        private List<FilesResultItem> filesResult;

        public List<FilesResultItem> getFilesResult() {
            return filesResult;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FilesResultItem {

        @JsonProperty("status")
        private Status status;

        @JsonProperty("store")
        private String store;

        @JsonProperty("fileChedId")
        private String fileChedId;

        @JsonProperty("fileAlfId")
        private String fileAlfId;

        public Status getStatus() {
            return status;
        }

        public String getStore() {
            return store;
        }

        public String getFileChedId() {
            return fileChedId;
        }

        public String getFileAlfId() {
            return fileAlfId;
        }
    }
}

