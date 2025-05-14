package models.cdp.filestore.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConverterData {

    @JsonProperty("dstFileFormat")
    private String dstFileFormat;

    @JsonProperty("dstFileName")
    private String dstFileName;

    @JsonProperty("html")
    private String html;

    @JsonProperty("text")
    private String text;

    @JsonProperty("srcVersionSeriesGuid")
    private String srcVersionSeriesGuid;

    public ConverterData setDstFileFormat(String dstFileFormat) {
        this.dstFileFormat = dstFileFormat;
        return this;
    }

    public ConverterData setDstFileName(String dstFileName) {
        this.dstFileName = dstFileName;
        return this;
    }

    public ConverterData setHtml(String html) {
        this.html = html;
        return this;
    }

    public ConverterData setText(String text) {
        this.text = text;
        return this;
    }

    public ConverterData setSrcVersionSeriesGuid(String srcVersionSeriesGuid) {
        this.srcVersionSeriesGuid = srcVersionSeriesGuid;
        return this;
    }
}