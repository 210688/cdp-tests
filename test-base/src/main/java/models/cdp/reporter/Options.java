package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Options {

    @JsonProperty("placeholderCode")
    private String placeholderCode;

    @JsonProperty("onProcess")
    private String onProcess;

    @JsonProperty("jsonSourceDescr")
    private String jsonSourceDescr;

    @JsonProperty("xwpfResultDocumentDescr")
    private String xwpfResultDocumentDescr;

    @JsonProperty("strictCheckMode")
    private Boolean strictCheckMode;

    @JsonProperty("xwpfTemplateDocumentDescr")
    private String xwpfTemplateDocumentDescr;

    public String getPlaceholderCode() {
        return placeholderCode;
    }

    public Options setPlaceholderCode(String placeholderCode) {
        this.placeholderCode = placeholderCode;
        return this;
    }

    public String getOnProcess() {
        return onProcess;
    }

    public Options setOnProcess(String onProcess) {
        this.onProcess = onProcess;
        return this;
    }

    public String getJsonSourceDescr() {
        return jsonSourceDescr;
    }

    public Options setJsonSourceDescr(String jsonSourceDescr) {
        this.jsonSourceDescr = jsonSourceDescr;
        return this;
    }

    public String getXwpfResultDocumentDescr() {
        return xwpfResultDocumentDescr;
    }

    public Options setXwpfResultDocumentDescr(String xwpfResultDocumentDescr) {
        this.xwpfResultDocumentDescr = xwpfResultDocumentDescr;
        return this;
    }

    public Boolean getStrictCheckMode() {
        return strictCheckMode;
    }

    public Options setStrictCheckMode(Boolean strictCheckMode) {
        this.strictCheckMode = strictCheckMode;
        return this;
    }

    public String getXwpfTemplateDocumentDescr() {
        return xwpfTemplateDocumentDescr;
    }

    public Options setXwpfTemplateDocumentDescr(String xwpfTemplateDocumentDescr) {
        this.xwpfTemplateDocumentDescr = xwpfTemplateDocumentDescr;
        return this;
    }
}