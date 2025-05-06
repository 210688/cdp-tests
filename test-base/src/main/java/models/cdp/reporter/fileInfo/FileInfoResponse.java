package models.cdp.reporter.fileInfo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class FileInfoResponse{

    @JsonProperty("fileName")
    private String fileName;

    @JsonProperty("dateCreated")
    private String dateCreated;

    @JsonProperty("dateLastModified")
    private String dateLastModified;

    @JsonProperty("versionSeriesGuid")
    private String versionSeriesGuid;

    @JsonProperty("fileTypeRu")
    private String fileTypeRu;

    @JsonProperty("hasWarnings")
    private Boolean hasWarnings;

    @JsonProperty("fileSize")
    private Integer fileSize;

    @JsonProperty("objectGuid")
    private String objectGuid;

    @JsonProperty("mimeType")
    private String mimeType;

    @JsonProperty("fileType")
    private String fileType;
}