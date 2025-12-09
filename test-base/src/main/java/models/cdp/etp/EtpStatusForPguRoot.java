package models.cdp.etp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EtpStatusForPguRoot {
    @JsonProperty("version")
    private String version;

    @JsonProperty("service")
    private String service;

    @JsonProperty("statusCode")
    private int statusCode;

    @JsonProperty("documentType")
    private DocumentType documentType;

    @JsonProperty("system")
    private String system;

    @JsonProperty("serviceNumber")
    private String serviceNumber;

    @JsonProperty("ssoId")
    private String ssoId;

    @JsonProperty("id")
    private String id;

    @JsonProperty("typeCode")
    private String typeCode;

    @JsonProperty("statusForPguV6_1Doc")
    private StatusForPguV6_1Doc statusForPguV6_1Doc;

    public String getVersion() {
        return version;
    }

    public String getService() {
        return service;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getSystem() {
        return system;
    }

    public String getServiceNumber() {
        return serviceNumber;
    }

    public String getSsoId() {
        return ssoId;
    }

    public String getId() {
        return id;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public StatusForPguV6_1Doc getStatusForPguV6_1Doc() {
        return statusForPguV6_1Doc;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocumentType {

        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;

        @JsonProperty("typeClass")
        private String typeClass;

        @JsonProperty("rootNodeClass")
        private String rootNodeClass;

        @JsonProperty("schemaName")
        private String schemaName;

        @JsonProperty("virtual")
        private boolean virtual;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getTypeClass() {
            return typeClass;
        }

        public String getRootNodeClass() {
            return rootNodeClass;
        }

        public String getSchemaName() {
            return schemaName;
        }

        public boolean isVirtual() {
            return virtual;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StatusForPguV6_1Doc {

        @JsonProperty("id")
        private String id;

        @JsonProperty("StatusForPGUV6_1")
        private StatusForPGUV6_1 statusForPGUV6_1;

        public String getId() {
            return id;
        }

        public StatusForPGUV6_1 getStatusForPGUV6_1() {
            return statusForPGUV6_1;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class StatusForPGUV6_1 {

            @JsonProperty("docHeader")
            private DocHeader docHeader;

            @JsonProperty("CoordinateStatusMessage")
            private CoordinateStatusMessage coordinateStatusMessage;

            public DocHeader getDocHeader() {
                return docHeader;
            }

            public CoordinateStatusMessage getCoordinateStatusMessage() {
                return coordinateStatusMessage;
            }

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class DocHeader {

                @JsonProperty("SERVICE")
                private String service;

                @JsonProperty("DOC_ID")
                private String docId;

                @JsonProperty("PSO_DATE")
                private String psoDate;  // Можно заменить на Date, если нужно парсить

                @JsonProperty("ssoId")
                private String ssoId;

                @JsonProperty("SYSTEM")
                private String system;

                public String getService() {
                    return service;
                }

                public String getDocId() {
                    return docId;
                }

                public String getPsoDate() {
                    return psoDate;
                }

                public String getSsoId() {
                    return ssoId;
                }

                public String getSystem() {
                    return system;
                }
            }

            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class CoordinateStatusMessage {

                @JsonProperty("CoordinateStatusDataMessage")
                private CoordinateStatusDataMessage coordinateStatusDataMessage;

                public CoordinateStatusDataMessage getCoordinateStatusDataMessage() {
                    return coordinateStatusDataMessage;
                }

                @JsonIgnoreProperties(ignoreUnknown = true)
                public static class CoordinateStatusDataMessage {

                    @JsonProperty("ResponseDate")
                    private String responseDate;  // Можно заменить на Date

                    @JsonProperty("PlanDate")
                    private String planDate;  // Может быть null

                    @JsonProperty("Status")
                    private Status status;

                    @JsonProperty("Responsible")
                    private Responsible responsible;

                    @JsonProperty("ServiceNumber")
                    private String serviceNumber;

                    @JsonProperty("Department")
                    private String department;  // Может быть null

                    public String getResponseDate() {
                        return responseDate;
                    }

                    public String getPlanDate() {
                        return planDate;
                    }

                    public Status getStatus() {
                        return status;
                    }

                    public Responsible getResponsible() {
                        return responsible;
                    }

                    public String getServiceNumber() {
                        return serviceNumber;
                    }

                    public String getDepartment() {
                        return department;
                    }

                    @JsonIgnoreProperties(ignoreUnknown = true)
                    public static class Status {

                        @JsonProperty("StatusCode")
                        private int statusCode;

                        @JsonProperty("StatusTitle")
                        private String statusTitle;

                        @JsonProperty("StatusDate")
                        private String statusDate;  // Можно заменить на Date

                        public int getStatusCode() {
                            return statusCode;
                        }

                        public String getStatusTitle() {
                            return statusTitle;
                        }

                        public String getStatusDate() {
                            return statusDate;
                        }
                    }

                    @JsonIgnoreProperties(ignoreUnknown = true)
                    public static class Responsible {

                        @JsonProperty("LastName")
                        private String lastName;

                        @JsonProperty("FirstName")
                        private String firstName;

                        @JsonProperty("MiddleName")
                        private String middleName;

                        @JsonProperty("JobTitle")
                        private String jobTitle;

                        public String getLastName() {
                            return lastName;
                        }

                        public String getFirstName() {
                            return firstName;
                        }

                        public String getMiddleName() {
                            return middleName;
                        }

                        public String getJobTitle() {
                            return jobTitle;
                        }
                    }
                }
            }
        }
    }
}

