package models.cdp.orgprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgprofileUpdate {
    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("code")
    private String code;


    public OrgprofileUpdate setDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public OrgprofileUpdate setCode(String code) {
        this.code = code;
        return this;
    }
}
