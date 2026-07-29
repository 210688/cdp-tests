package models.cdp.filestore.folders;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Data
public class Attrs{

    @JsonProperty("folderTypeID")
    private String folderTypeID;

    @JsonProperty("description")
    private String description;

    @JsonProperty("folderSourceReference")
    private String folderSourceReference;

    @JsonProperty("folderEntityID")
    private String folderEntityID;

    @JsonProperty("folderIsHidden")
    private Boolean folderIsHidden;
}