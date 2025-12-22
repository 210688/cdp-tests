package models.cdp.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccessRoot {
    @JsonProperty("id")
    private String id;

    @JsonProperty("access")
    private Access access;

    public String getId() {
        return id;
    }

    public Access getAccess() {
        return access;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Access {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("documentDate")
        private String documentDate;

        @JsonProperty("documentNumber")
        private int documentNumber;

        @JsonProperty("status")
        private Status status;

        @JsonProperty("creator")
        private Creator creator;

        @JsonProperty("request")
        private Request request;

        @JsonProperty("result")
        private Result result;

        public String getDocumentId() {
            return documentId;
        }

        public String getDocumentDate() {
            return documentDate;
        }

        public int getDocumentNumber() {
            return documentNumber;
        }

        public Status getStatus() {
            return status;
        }

        public Creator getCreator() {
            return creator;
        }

        public Request getRequest() {
            return request;
        }

        public Result getResult() {
            return result;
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
        public static class Creator {

            @JsonProperty("login")
            private String login;

            @JsonProperty("fio")
            private String fio;

            @JsonProperty("email")
            private String email;

            public String getLogin() {
                return login;
            }

            public String getFio() {
                return fio;
            }

            public String getEmail() {
                return email;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Request {

            @JsonProperty("system")
            private System system;

            @JsonProperty("role")
            private List<Role> role;

            @JsonProperty("user")
            private List<User> user;

            public System getSystem() {
                return system;
            }

            public List<Role> getRole() {
                return role;
            }

            public List<User> getUser() {
                return user;
            }

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class System {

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

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class User {

                @JsonProperty("login")
                private String login;

                @JsonProperty("fio")
                private String fio;

                @JsonProperty("email")
                private String email;

                public String getLogin() {
                    return login;
                }

                public String getFio() {
                    return fio;
                }

                public String getEmail() {
                    return email;
                }
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Result {

            // Пустой объект, нет полей
        }
    }
}

