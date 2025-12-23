package models.cdp.orgprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgProfileRoot {
    @JsonProperty("id")
    private String id;

    @JsonProperty("orgprofile")
    private OrgProfile orgprofile;

    public String getId() {
        return id;
    }

    public OrgProfile getOrgprofile() {
        return orgprofile;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrgProfile {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("parentCode")
        private String parentCode;

        @JsonProperty("code")
        private String code;

        public String getDocumentId() {
            return documentId;
        }

        public String getParentCode() {
            return parentCode;
        }

        public String getCode() {
            return code;
        }
    }
}
