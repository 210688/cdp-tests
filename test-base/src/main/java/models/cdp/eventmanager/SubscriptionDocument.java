package models.cdp.eventmanager;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionDocument {

    @JsonProperty("id")
    private String id;

    @JsonProperty("folderId")
    private String folderId;

    public String getId() {
        return id;
    }

    public String getFolderId() {
        return folderId;
    }
}

