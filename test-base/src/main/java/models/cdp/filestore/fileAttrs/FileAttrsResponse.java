package models.cdp.filestore.fileAttrs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileAttrsResponse{

    @JsonProperty("newFileName")
    private String newFileName;

    @JsonProperty("deltaFileAttrs")
    private DeltaFileAttrs deltaFileAttrs;

    public FileAttrsResponse setNewFileName(String newFileName) {
        this.newFileName = newFileName;
        return this;
    }
}