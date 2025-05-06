package models.cdp.filestore.sdsdv;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FilesAndFoldersData {
    public String id;
    public String parentId;
    public String path;
    public String name;
    public Attrs attrs;
    public List<File> files;

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Attrs {
        public String folderTypeID;
        public String folderEntityID;
        public String folderSourceReference;
        public String description;
        public boolean folderIsHidden;
    }

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class File {
        public String id;
        public String versionSeriesId;
        public String name;
        public int size;
        public String mimeType;
        public String dateCreated;
        public String dateLastModified;
        public FileAttrs attrs;

        @Getter
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class FileAttrs {
            public String docTypeID;
            public String docEntityID;
            public boolean docIsHidden;
        }
    }
}
