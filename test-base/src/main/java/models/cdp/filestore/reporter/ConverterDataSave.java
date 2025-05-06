package models.cdp.filestore.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({"dstFileFormat", "filenetDestination", "text"})
@Data
@Builder
public class ConverterDataSave {
    @JsonProperty("dstFileFormat")
    private String dstFileFormat;
    @JsonProperty("html")
    private String html;
    @JsonProperty("text")
    private String text;
    @JsonProperty("filenetDestination")
    private FilenetDestination filenetDestination;
    @JsonProperty("srcVersionSeriesGuid")
    private String srcVersionSeriesGuid;

    @Data
    @Builder
    public static class FilenetDestination {
        @JsonProperty("fileName")
        private String fileName;
        @JsonProperty("fileType")
        private String fileType;
        @JsonProperty("folderGuid")
        private String folderGuid;
        @JsonProperty("versionSeriesGuid")
        private String versionSeriesGuid;
    }
}