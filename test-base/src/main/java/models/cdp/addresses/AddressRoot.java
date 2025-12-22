package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressRoot {
    @JsonProperty("id")
    private String id;

    @JsonProperty("address")
    private Address address;

    public String getId() {
        return id;
    }

    public Address getAddress() {
        return address;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Address {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("globalId")
        private String globalId;

        @JsonProperty("documentDate")
        private String documentDate;

        @JsonProperty("unom")
        private String unom;

        @JsonProperty("settlement")
        private String settlement;

        @JsonProperty("street")
        private String street;

        @JsonProperty("house")
        private House house;

        @JsonProperty("corps")
        private Corps corps;

        @JsonProperty("building")
        private Building building;

        @JsonProperty("prefect")
        private Prefect prefect;

        @JsonProperty("district")
        private District district;

        @JsonProperty("fullAddress")
        private String fullAddress;

        @JsonProperty("isDeleted")
        private boolean isDeleted;

        public String getDocumentId() {
            return documentId;
        }

        public String getGlobalId() {
            return globalId;
        }

        public String getDocumentDate() {
            return documentDate;
        }

        public String getUnom() {
            return unom;
        }

        public String getSettlement() {
            return settlement;
        }

        public String getStreet() {
            return street;
        }

        public House getHouse() {
            return house;
        }

        public Corps getCorps() {
            return corps;
        }

        public Building getBuilding() {
            return building;
        }

        public Prefect getPrefect() {
            return prefect;
        }

        public District getDistrict() {
            return district;
        }

        public String getFullAddress() {
            return fullAddress;
        }

        public boolean isDeleted() {
            return isDeleted;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class House {

        @JsonProperty("type")
        private String type;

        @JsonProperty("value")
        private String value;

        public String getType() {
            return type;
        }

        public String getValue() {
            return value;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Corps {
        // Пустой класс, так как в JSON это {}
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Building {

        @JsonProperty("type")
        private String type;

        @JsonProperty("value")
        private String value;

        public String getType() {
            return type;
        }

        public String getValue() {
            return value;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Prefect {

        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class District {

        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }
}

