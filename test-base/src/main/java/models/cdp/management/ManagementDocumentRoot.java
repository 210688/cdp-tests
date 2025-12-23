package models.cdp.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementDocumentRoot {

    @JsonProperty("id")
    private String id;

    @JsonProperty("DOCUMENT")
    private Document document;

    public String getId() {
        return id;
    }

    public Document getDocument() {
        return document;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Document {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("status")
        private Status status;

        @JsonProperty("systemCode")
        private String systemCode;

        @JsonProperty("regNumber")
        private int regNumber;

        @JsonProperty("regDate")
        private String regDate;

        @JsonProperty("regCreator")
        private RegCreator regCreator;

        @JsonProperty("regOrganization")
        private RegOrganization regOrganization;

        @JsonProperty("regUsers")
        private List<RegUser> regUsers;

        @JsonProperty("regMethod")
        private String regMethod;

        public String getDocumentId() {
            return documentId;
        }

        public Status getStatus() {
            return status;
        }

        public String getSystemCode() {
            return systemCode;
        }

        public int getRegNumber() {
            return regNumber;
        }

        public String getRegDate() {
            return regDate;
        }

        public RegCreator getRegCreator() {
            return regCreator;
        }

        public RegOrganization getRegOrganization() {
            return regOrganization;
        }

        public List<RegUser> getRegUsers() {
            return regUsers;
        }

        public String getRegMethod() {
            return regMethod;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Status {

            @JsonProperty("code")
            private String code;

            @JsonProperty("name")
            private String name;

            @JsonProperty("color")
            private String color;

            public String getCode() {
                return code;
            }

            public String getName() {
                return name;
            }

            public String getColor() {
                return color;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RegCreator {

            @JsonProperty("fio")
            private String fio;

            public String getFio() {
                return fio;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RegOrganization {

            @JsonProperty("name")
            private String name;

            @JsonProperty("inn")
            private String inn;

            @JsonProperty("ogrn")
            private String ogrn;

            @JsonProperty("type")
            private String type;

            public String getName() {
                return name;
            }

            public String getInn() {
                return inn;
            }

            public String getOgrn() {
                return ogrn;
            }

            public String getType() {
                return type;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RegUser {

            @JsonProperty("lastName")
            private String lastName;

            @JsonProperty("firstName")
            private String firstName;

            @JsonProperty("middleName")
            private String middleName;

            @JsonProperty("snils")
            private String snils;

            @JsonProperty("email")
            private String email;

            @JsonProperty("post")
            private String post;

            @JsonProperty("phone")
            private String phone;

            public String getLastName() {
                return lastName;
            }

            public String getFirstName() {
                return firstName;
            }

            public String getMiddleName() {
                return middleName;
            }

            public String getSnils() {
                return snils;
            }

            public String getEmail() {
                return email;
            }

            public String getPost() {
                return post;

            }
            public String getPhone() {
                return phone;
            }
        }
    }
}
