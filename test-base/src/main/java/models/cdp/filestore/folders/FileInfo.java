package models.cdp.filestore.folders;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FileInfo {
    private String id;
    private String versionSeriesId;
    private String name;
    private long size;
    private String mimeType;
    private String dateCreated;
    private String dateLastModified;
}