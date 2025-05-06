package models.cdp.filestore;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FileAttributes {
    private final String fileId;
    private final String trimmedFileId;
    private final String refToSignature;
    private String id;
    private String versionSeriesId;
    private String name;
    private int size;
    private String mimeType;
    private String dateCreated;
    private String dateLastModified;
    private Documents.Attributes attrs;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    public static class Attributes {
        private String docTypeID;
        private String docEntityID;
        public String refToSignature;
        public List<String> refToSignatureList;
        private boolean docIsHidden;
    }

    public FileAttributes(Documents filesAttributes) {
        if (filesAttributes == null) {
            throw new IllegalArgumentException("filesAttributes не может содержать null");
        }

        this.fileId = filesAttributes.getId();
        this.trimmedFileId = this.fileId.split(";")[0];
        this.refToSignature = filesAttributes.getAttrs().getRefToSignature();
    }
}
