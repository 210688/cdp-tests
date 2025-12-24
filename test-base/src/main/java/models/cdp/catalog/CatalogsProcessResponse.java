package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogsProcessResponse {

    @JsonProperty("processId")
    private String processId;

    @JsonProperty("publishProcessId")
    private String publishProcessId;

    @JsonProperty("status")
    private int status;

    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    public String getPublishProcessId() {
        return publishProcessId;
    }

    public void setPublishProcessId(String publishProcessId) {
        this.publishProcessId = publishProcessId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
