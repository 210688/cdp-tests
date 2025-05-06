package models.cdp.bus;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificationRequest {
    @JsonProperty("status")
    private String status;

    @JsonProperty("senderName")
    private String senderName;

    @JsonProperty("senderAddress")
    private String senderAddress;

    @JsonProperty("notificationBusId")
    private String notificationBusId;

    @JsonProperty("placeHolderValues")
    private List<String> placeHolderValues;

    @JsonProperty("documentLink")
    private String documentLink;

    @JsonProperty("senderCode")
    private String senderCode;

    @JsonProperty("recipientUsers")
    private List<String> recipientUsers;

    @JsonProperty("notificationCode")
    private String notificationCode;

    @JsonProperty("recipientGroups")
    private Object recipientGroups;

    public String getSenderName() {
        return senderName;
    }

    public NotificationRequest setSenderName(String senderName) {
        this.senderName = senderName;
        return this;
    }

    public String getSenderAddress() {
        return senderAddress;
    }

    public NotificationRequest setSenderAddress(String senderAddress) {
        this.senderAddress = senderAddress;
        return this;
    }

    public String getNotificationBusId() {
        return notificationBusId;
    }

    public NotificationRequest setNotificationBusId(String notificationBusId) {
        this.notificationBusId = notificationBusId;
        return this;
    }

    public List<String> getPlaceHolderValues() {
        return placeHolderValues;
    }

    public NotificationRequest setPlaceHolderValues(List<String> placeHolderValues) {
        this.placeHolderValues = placeHolderValues;
        return this;
    }

    public String getDocumentLink() {
        return documentLink;
    }

    public NotificationRequest setDocumentLink(String documentLink) {
        this.documentLink = documentLink;
        return this;
    }

    public String getSenderCode() {
        return senderCode;
    }

    public NotificationRequest setSenderCode(String senderCode) {
        this.senderCode = senderCode;
        return this;
    }

    public List<String> getRecipientUsers() {
        return recipientUsers;
    }

    public NotificationRequest setRecipientUsers(List<String> recipientUsers) {
        this.recipientUsers = recipientUsers;
        return this;
    }

    public String getNotificationCode() {
        return notificationCode;
    }

    public NotificationRequest setNotificationCode(String notificationCode) {
        this.notificationCode = notificationCode;
        return this;
    }
    public String getStatus() {
        return status;
    }
    public NotificationRequest setStatus(String status) {
        this.status = status;
        return this;
    }

    public Object getRecipientGroups() {
        return recipientGroups;
    }

    public NotificationRequest setRecipientGroups(Object recipientGroups) {
        this.recipientGroups = recipientGroups;
        return this;
    }
}