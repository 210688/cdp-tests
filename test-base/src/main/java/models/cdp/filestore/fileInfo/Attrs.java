package models.cdp.filestore.fileInfo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;


@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attrs{

    @JsonProperty("refToSignatureList")
    private List<String> refToSignatureList;

    @JsonProperty("docEntityID")
    private String docEntityID;

    @JsonProperty("refToSignature")
    private String refToSignature;

    @JsonProperty("docTypeID")
    private String docTypeID;

    @JsonProperty("docIsHidden")
    private Boolean docIsHidden;

    @JsonProperty("description")
    private String description;
}