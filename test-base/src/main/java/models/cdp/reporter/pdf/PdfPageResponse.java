package models.cdp.reporter.pdf;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class PdfPageResponse {

    @JsonProperty("fontDefinition")
    private FontDefinition fontDefinition;

    @JsonProperty("pageNumberOrLabelTemplate")
    private String pageNumberOrLabelTemplate;

    @JsonProperty("position")
    private Position position;

    @JsonProperty("skipFirstPages")
    private Integer skipFirstPages;

    @JsonProperty("startFrom")
    private Integer startFrom;

    @JsonProperty("versionSeriesGuid")
    private String versionSeriesGuid;

    @JsonProperty("resFileName")
    private String resFileName;

    @JsonProperty("skipLastPages")
    private Integer skipLastPages;
}