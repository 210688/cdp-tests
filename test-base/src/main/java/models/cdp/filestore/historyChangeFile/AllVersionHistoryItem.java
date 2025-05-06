package models.cdp.filestore.historyChangeFile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class AllVersionHistoryItem{

    @JsonProperty("modifiedAt")
    private String modifiedAt;

    @JsonProperty("modifiedByUser")
    private String modifiedByUser;

    @JsonProperty("version")
    private String version;
}