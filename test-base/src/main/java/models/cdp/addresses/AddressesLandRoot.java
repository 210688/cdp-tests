package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressesLandRoot {
    @JsonProperty("id")
    private String id;

    @JsonProperty("land")
    private Land land;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Land getLand() {
        return land;
    }

    public void setLand(Land land) {
        this.land = land;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Land {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("odopm")
        private Odopm odopm;

        @JsonProperty("utilization")
        private List<UtilizationItem> utilization;

        public String getDocumentId() {
            return documentId;
        }

        public void setDocumentId(String documentId) {
            this.documentId = documentId;
        }

        public Odopm getOdopm() {
            return odopm;
        }

        public void setOdopm(Odopm odopm) {
            this.odopm = odopm;
        }

        public List<UtilizationItem> getUtilization() {
            return utilization;
        }

        public void setUtilization(List<UtilizationItem> utilization) {
            this.utilization = utilization;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Odopm {

            @JsonProperty("odopmDatasetId")
            private String odopmDatasetId;

            @JsonProperty("odopmId")
            private String odopmId;

            public String getOdopmDatasetId() {
                return odopmDatasetId;
            }

            public void setOdopmDatasetId(String odopmDatasetId) {
                this.odopmDatasetId = odopmDatasetId;
            }

            public String getOdopmId() {
                return odopmId;
            }

            public void setOdopmId(String odopmId) {
                this.odopmId = odopmId;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class UtilizationItem {

        }
    }
}

