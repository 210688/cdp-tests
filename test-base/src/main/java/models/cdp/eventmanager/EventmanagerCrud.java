package models.cdp.eventmanager;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record EventmanagerCrud(
        @JsonProperty("id") String id,
        @JsonProperty("folderId") String folderId,
        @JsonProperty("Subscription") Subscription subscription
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Subscription(
            @JsonProperty("folderGUID") String folderGUID,
            @JsonProperty("documentID") String documentID,
            @JsonProperty("SubscriptionData") SubscriptionData subscriptionData
    ) {
    }
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubscriptionData(
            @JsonProperty("subscriptionTypeCode") String subscriptionTypeCode,
            @JsonProperty("subscriptionDate") String subscriptionDate,
            @JsonProperty("subscriberCode") String subscriberCode,
            @JsonProperty("user") String user,
            @JsonProperty("fileId") String fileId,
            @JsonProperty("reason") String reason,
            @JsonProperty("archive") boolean archive,
            @JsonProperty("archiveReason") String archiveReason,
            @JsonProperty("archiveDate") String archiveDate,
            @JsonProperty("archiveUser") String archiveUser
    ) {
    }
}