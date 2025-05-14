package models.cdp.filestore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Documents {
    private String id;
    private String versionSeriesId;
    private String name;
    private int size;
    private String mimeType;
    private String dateCreated;
    private String dateLastModified;
    private Attributes attrs;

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
}