package models.cdp.erknm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErknmRoot {

    private InspectionDecision inspectionDecision;
    private String id;
    private String folderId;

    public InspectionDecision getInspectionDecision() {
        return inspectionDecision;
    }

    public String getId() {
        return id;
    }

    public String getFolderId() {
        return folderId;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InspectionDecision {
        private String documentId;
        private String folderId;
        @JsonProperty("InspectionDecisionID")
        private String inspectionDecisionID;
        private String docKey;
        private int sendToRin;
        private String objectId;
        private String objectIdSdp;
        private Status status;
        private String regNum;
        private CheckOrg checkOrg;
        private String checkOrgId;
        private CheckInfo checkInfo;
        private CheckPeriod checkPeriod;
        private List<Event> event;
        private List<String> checkDocuments;
        private DecisionSigned decisionSigned;
        private DecisionPrepared decisionPrepared;
        private ErknmInfo erknmInfo;
        private Map<String, Object> erknmInfoFromRin;
        private Map<String, Object> notice;
        private List<KnmResult> knmResult;

        public String getDocumentId() {
            return documentId;
        }

        public String getFolderId() {
            return folderId;
        }

        public String getInspectionDecisionID() {
            return inspectionDecisionID;
        }

        public String getDocKey() {
            return docKey;
        }

        public int getSendToRin() {
            return sendToRin;
        }

        public String getObjectId() {
            return objectId;
        }

        public String getObjectIdSdp() {
            return objectIdSdp;
        }

        public Status getStatus() {
            return status;
        }

        public String getRegNum() {
            return regNum;
        }

        public CheckOrg getCheckOrg() {
            return checkOrg;
        }

        public String getCheckOrgId() {
            return checkOrgId;
        }

        public CheckInfo getCheckInfo() {
            return checkInfo;
        }

        public CheckPeriod getCheckPeriod() {
            return checkPeriod;
        }

        public List<Event> getEvent() {
            return event;
        }

        public List<String> getCheckDocuments() {
            return checkDocuments;
        }

        public DecisionSigned getDecisionSigned() {
            return decisionSigned;
        }

        public DecisionPrepared getDecisionPrepared() {
            return decisionPrepared;
        }

        public ErknmInfo getErknmInfo() {
            return erknmInfo;
        }

        public Map<String, Object> getErknmInfoFromRin() {
            return erknmInfoFromRin;
        }

        public Map<String, Object> getNotice() {
            return notice;
        }

        public List<KnmResult> getKnmResult() {
            return knmResult;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        private String statusCode;
        private String statusName;
        private String statusColour;

        public String getStatusCode() {
            return statusCode;
        }

        public String getStatusName() {
            return statusName;
        }

        public String getStatusColour() {
            return statusColour;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckOrg {
        private String orgID;
        private OrgRole orgRole;
        private OrgType orgType;
        private String orgFullName;
        private String orgShortName;
        private String ogrn;
        private String inn;

        public String getOrgID() {
            return orgID;
        }

        public OrgRole getOrgRole() {
            return orgRole;
        }

        public OrgType getOrgType() {
            return orgType;
        }

        public String getOrgFullName() {
            return orgFullName;
        }

        public String getOrgShortName() {
            return orgShortName;
        }

        public String getOgrn() {
            return ogrn;
        }

        public String getInn() {
            return inn;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrgRole {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrgType {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckInfo {
        private ControlType controlType;
        private String inspectionReasonNum;
        private String inspectionReasonDate;
        private InspectionReason inspectionReason;
        private String inspectionReasonNPA;
        private CheckType checkType;
        private CheckSubType checkSubType;
        private List<Inspect> inspects;
        private Experts experts;
        private List<CheckSubject> checkSubject;
        private CheckObject checkObject;
        private String checkAddress;
        private List<Map<String, Object>> checkOPO;

        public ControlType getControlType() {
            return controlType;
        }

        public String getInspectionReasonNum() {
            return inspectionReasonNum;
        }

        public String getInspectionReasonDate() {
            return inspectionReasonDate;
        }

        public InspectionReason getInspectionReason() {
            return inspectionReason;
        }

        public String getInspectionReasonNPA() {
            return inspectionReasonNPA;
        }

        public CheckType getCheckType() {
            return checkType;
        }

        public CheckSubType getCheckSubType() {
            return checkSubType;
        }

        public List<Inspect> getInspects() {
            return inspects;
        }

        public Experts getExperts() {
            return experts;
        }

        public List<CheckSubject> getCheckSubject() {
            return checkSubject;
        }

        public CheckObject getCheckObject() {
            return checkObject;
        }

        public String getCheckAddress() {
            return checkAddress;
        }

        public List<Map<String, Object>> getCheckOPO() {
            return checkOPO;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ControlType {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InspectionReason {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckType {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckSubType {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Inspect {
        private ResponsibleRole responsibleRole;
        private String login;
        private String fioFull;
        private String fioShort;
        private String post;
        private String postCode;
        private String postCodeForErknm;
        private Department department;

        public ResponsibleRole getResponsibleRole() {
            return responsibleRole;
        }

        public String getLogin() {
            return login;
        }

        public String getFioFull() {
            return fioFull;
        }

        public String getFioShort() {
            return fioShort;
        }

        public String getPost() {
            return post;
        }

        public String getPostCode() {
            return postCode;
        }

        public String getPostCodeForErknm() {
            return postCodeForErknm;
        }

        public Department getDepartment() {
            return department;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResponsibleRole {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Department {
        private String departmentFull;
        private String departmentCode;
        private String departmentShort;

        public String getDepartmentFull() {
            return departmentFull;
        }

        public String getDepartmentCode() {
            return departmentCode;
        }

        public String getDepartmentShort() {
            return departmentShort;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Experts {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckSubject {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckObject {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckPeriod {
        private String checkStartDate;
        private String checkEndDate;
        private String interactionDurationHour;

        public String getCheckStartDate() {
            return checkStartDate;
        }

        public String getCheckEndDate() {
            return checkEndDate;
        }

        public String getInteractionDurationHour() {
            return interactionDurationHour;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Event {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DecisionSigned {
        private ResponsibleRole responsibleRole;
        private String fioFull;
        private String fioShort;
        private String post;
        private String postCode;
        private String postCodeForErknm;
        private Department department;

        public ResponsibleRole getResponsibleRole() {
            return responsibleRole;
        }

        public String getFioFull() {
            return fioFull;
        }

        public String getFioShort() {
            return fioShort;
        }

        public String getPost() {
            return post;
        }

        public String getPostCode() {
            return postCode;
        }

        public String getPostCodeForErknm() {
            return postCodeForErknm;
        }

        public Department getDepartment() {
            return department;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DecisionPrepared {
        private ResponsibleRole responsibleRole;
        private String fioShort;
        private String post;
        private String postCode;
        private String postCodeForErknm;
        private Department department;

        public ResponsibleRole getResponsibleRole() {
            return responsibleRole;
        }

        public String getFioShort() {
            return fioShort;
        }

        public String getPost() {
            return post;
        }

        public String getPostCode() {
            return postCode;
        }

        public String getPostCodeForErknm() {
            return postCodeForErknm;
        }

        public Department getDepartment() {
            return department;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ErknmInfo {
        private String erknmDate;
        private ErknmSendStatus erknmSendStatus;
        private String taskNumber;

        public String getErknmDate() {
            return erknmDate;
        }

        public ErknmSendStatus getErknmSendStatus() {
            return erknmSendStatus;
        }

        public String getTaskNumber() {
            return taskNumber;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ErknmSendStatus {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class KnmResult {
        private DocType docType;
        private String docDate;
        private String docNum;
        private String id;

        public DocType getDocType() {
            return docType;
        }

        public String getDocDate() {
            return docDate;
        }

        public String getDocNum() {
            return docNum;
        }

        public String getId() {
            return id;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocType {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }
}
