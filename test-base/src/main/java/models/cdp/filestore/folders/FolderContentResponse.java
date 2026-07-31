package models.cdp.filestore.folders;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FolderContentResponse {
    private String id;
    private String parentId;
    private String path;
    private String name;
    private Attrs attrs;
    private List<FileInfo> files;
}