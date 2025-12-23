package models.cdp.access;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccessFolderRequestRoot {
    @JsonProperty("folderId")
    private String folderId;

    @JsonProperty("id")
    private String id;

    @JsonProperty("request")
    private Request request;

    public String getFolderId() {
        return folderId;
    }

    public String getId() {
        return id;
    }

    public Request getRequest() {
        return request;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Request {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("documentNumber")
        private String documentNumber;

        @JsonProperty("documentDate")
        private String documentDate;

        @JsonProperty("status")
        private Status status;

        @JsonProperty("author")
        private Author author;

        @JsonProperty("extNumber")
        private String extNumber;

        @JsonProperty("access")
        private List<Access> access;

        public String getDocumentId() {
            return documentId;
        }

        public String getDocumentNumber() {
            return documentNumber;
        }

        public String getDocumentDate() {
            return documentDate;
        }

        public Status getStatus() {
            return status;
        }

        public Author getAuthor() {
            return author;
        }

        public String getExtNumber() {
            return extNumber;
        }

        public List<Access> getAccess() {
            return access;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Status {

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
        public static class Author {

            @JsonProperty("login")
            private String login;

            @JsonProperty("fio")
            private String fio;

            @JsonProperty("organization")
            private String organization;

            @JsonProperty("mail")
            private String mail;

            public String getLogin() {
                return login;
            }

            public String getFio() {
                return fio;
            }

            public String getOrganization() {
                return organization;
            }

            public String getMail() {
                return mail;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Access {

            @JsonProperty("users")
            private List<User> users;

            @JsonProperty("roles")
            private List<Role> roles;

            @JsonProperty("check")
            private boolean check;

            public List<User> getUsers() {
                return users;
            }

            public List<Role> getRoles() {
                return roles;
            }

            public boolean isCheck() {
                return check;
            }

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class User {

                @JsonProperty("login")
                private String login;

                @JsonProperty("fio")
                private String fio;

                @JsonProperty("organization")
                private String organization;

                @JsonProperty("mail")
                private String mail;

                public String getLogin() {
                    return login;
                }

                public String getFio() {
                    return fio;
                }

                public String getOrganization() {
                    return organization;
                }

                public String getMail() {
                    return mail;
                }
            }

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Role {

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
    }
}
