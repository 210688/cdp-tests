package models.cdp.reporter.pdf;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class PdfPageRequest {

    private String appendedVersionSeriesGuid;
    private FilenetDestination filenetDestination;
    private int fromAppendedPdfPageNum;
    private int toAppendedPdfPageNum;
    private String versionSeriesGuid;
    private String resFileName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Builder
    public static class FilenetDestination {
        private List<FileAttr> fileAttrs;
        private String fileName;
        private String fileType;
        private String folderGuid;

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Getter
        @Builder
        public static class FileAttr {
            private String attrName;
            private String attrNameRu;
            private List<String> attrValues;
        }
    }
}

