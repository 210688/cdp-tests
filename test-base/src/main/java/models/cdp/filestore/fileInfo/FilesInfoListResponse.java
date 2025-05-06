package models.cdp.filestore.fileInfo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FilesInfoListResponse {

    @JsonProperty("dateCreated")
    private String dateCreated;

    @JsonProperty("dateLastModified")
    private String dateLastModified;

    @JsonProperty("size")
    private Integer size;

    @JsonProperty("versionSeriesId")
    private String versionSeriesId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private String id;

    @JsonProperty("mimeType")
    private String mimeType;

    @JsonProperty("attrs")
    private Attrs attrs;
}