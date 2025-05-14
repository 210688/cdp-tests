package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class DocumentData {
    private DocumentAttributes documentAttributes;
    private String newFileName;

    public DocumentData setDocumentAttributes(DocumentAttributes documentAttributes) {
        this.documentAttributes = documentAttributes;
        return this;
    }

    public DocumentData setNewFileName(String newFileName) {
        this.newFileName = newFileName;
        return this;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocumentAttributes {
        private String description;
        private String docEntityID;
        private boolean docIsHidden;
        private String docSourceReference;
        private String docTypeID;
        private String extCode;
        private String extObjLength;
        private String extObjMimeType;
        private String extPath;
        private String refToSignature;
        private List<String> refToSignatureList;
    }
}
