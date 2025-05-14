package models.cdp.reporter.document;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class Documents {

    private String appendedVersionSeriesGuid;
    private FilenetDestination filenetDestination;
    private int fromAppendedPdfPageNum;
    private int toAppendedPdfPageNum;
    private String versionSeriesGuid;
    private String resFileName;
    private Substitution substitution;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Builder
    public static class FilenetDestination {
        private List<FileAttr> fileAttrs;
        private String fileName;
        private String fileType;
        private String folderGuid;
        private String versionSeriesGuid;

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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Builder
    public static class Substitution {
        private String html;
        private String placeholder;
    }
}

