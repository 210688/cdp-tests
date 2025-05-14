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
public class AddPdfPageNumberOrLabel {

    private FilenetDestination filenetDestination;
    private FontDefinition fontDefinition;
    private String pageNumberOrLabelTemplate;
    private Position position;
    private Integer skipFirstPages;
    private Integer skipLastPages;
    private Integer startFrom;
    private String versionSeriesGuid;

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
    public static class FontDefinition {
        private String color;
        private String family;
        private int size;
        private String style;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Builder
    public static class Position {
        private String anchor;
        private int marginX;
        private int marginY;
    }
}