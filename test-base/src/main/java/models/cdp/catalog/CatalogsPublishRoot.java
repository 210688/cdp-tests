package models.cdp.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogsPublishRoot {

    @JsonProperty("id")
    private String id;

    @JsonProperty("publish")
    private Publish publish;

    public String getId() {
        return id;
    }

    public Publish getPublish() {
        return publish;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Publish {

        @JsonProperty("documentID")
        private String documentID;

        @JsonProperty("catalogSupplier")
        private String catalogSupplier;

        @JsonProperty("catalogRecipient")
        private String catalogRecipient;

        @JsonProperty("catalogCode")
        private int catalogCode;

        @JsonProperty("catalogName")
        private String catalogName;

        @JsonProperty("userGroup")
        private String userGroup;

        @JsonProperty("entryIds")
        private List<String> entryIds;

        @JsonProperty("publishProcessId")
        private String publishProcessId;

        public String getDocumentID() {
            return documentID;
        }

        public String getCatalogSupplier() {
            return catalogSupplier;
        }

        public String getCatalogRecipient() {
            return catalogRecipient;
        }

        public int getCatalogCode() {
            return catalogCode;
        }

        public String getCatalogName() {
            return catalogName;
        }

        public String getUserGroup() {
            return userGroup;
        }

        public List<String> getEntryIds() {
            return entryIds;
        }

        public String getPublishProcessId() {
            return publishProcessId;
        }
    }
}
