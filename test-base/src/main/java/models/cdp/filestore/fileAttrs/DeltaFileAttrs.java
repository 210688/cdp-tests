package models.cdp.filestore.fileAttrs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeltaFileAttrs{

    @JsonProperty("refToSignatureList")
    private List<String> refToSignatureList;

    @JsonProperty("extCode")
    private String extCode;

    @JsonProperty("docEntityID")
    private String docEntityID;

    @JsonProperty("extObjMimeType")
    private String extObjMimeType;

    @JsonProperty("extPath")
    private String extPath;

    @JsonProperty("refToSignature")
    private String refToSignature;

    @JsonProperty("docIsHidden")
    private Boolean docIsHidden;

    @JsonProperty("docTypeID")
    private String docTypeID;

    @JsonProperty("extObjLength")
    private String extObjLength;

    @JsonProperty("docSourceReference")
    private String docSourceReference;

    @JsonProperty("description")
    private String description;

    public DeltaFileAttrs setDescription(String description) {
        this.description = description;
        return this;
    }
}