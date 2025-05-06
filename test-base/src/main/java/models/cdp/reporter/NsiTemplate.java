package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NsiTemplate {

    @JsonProperty("templateCode")
    private String templateCode;

    public String getTemplateCode() {
        return templateCode;
    }

    public NsiTemplate setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
        return this;
    }
}


