package models.cdp.dicts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class DictionaryDataResponse {
    @JsonProperty("MetaDict")
    private MetaDict metaDict;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Builder
    public static class MetaDict {
        @JsonProperty("Nick")
        private String nick;
        @JsonProperty("Context")
        private String context;
        @JsonProperty("Name")
        private String name;
        @JsonProperty("Note")
        private String note;
        @JsonProperty("HierarchyDict")
        private int hierarchyDict;
        @JsonProperty("Deleted")
        private int deleted;
        @JsonProperty("SysName")
        private String sysName;
        @JsonProperty("Transfer")
        private int transfer;
    }
}