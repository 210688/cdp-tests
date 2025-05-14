package models.cdp.filestore.historyChangeFile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class VersionHistoryResponse {

    @JsonProperty("allVersionHistory")
    private List<AllVersionHistoryItem> allVersionHistory;

    @JsonProperty("versionSeriesId")
    private String versionSeriesId;
}