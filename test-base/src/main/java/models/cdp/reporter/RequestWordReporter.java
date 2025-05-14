package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestWordReporter {

    @JsonProperty("nsiTemplate")
    private NsiTemplate nsiTemplate;

    @JsonProperty("options")
    private Options options;

    @JsonProperty("jsonTxt")
    private String jsonTxt;

    @JsonProperty("rootJsonPath")
    private String rootJsonPath;

    public RequestWordReporter setNsiTemplate(NsiTemplate nsiTemplate) {
        this.nsiTemplate = nsiTemplate;
        return this;
    }

    public RequestWordReporter setOptions(Options options) {
        this.options = options;
        return this;
    }

    public RequestWordReporter setJsonTxt(String jsonTxt) {
        this.jsonTxt = jsonTxt;
        return this;
    }

    public RequestWordReporter setRootJsonPath(String rootJsonPath) {
        this.rootJsonPath = rootJsonPath;
        return this;
    }
}