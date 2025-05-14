package models.cdp.reporter.pdf.appendPages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class AppendedPdfPageResponse{

    @JsonProperty("fromAppendedPdfPageNum")
    private Integer fromAppendedPdfPageNum;

    @JsonProperty("versionSeriesGuid")
    private String versionSeriesGuid;

    @JsonProperty("appendedVersionSeriesGuid")
    private String appendedVersionSeriesGuid;

    @JsonProperty("resFileName")
    private String resFileName;

    @JsonProperty("toAppendedPdfPageNum")
    private Integer toAppendedPdfPageNum;
}