package models.cdp.eventmanager;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateSubscription {

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("subscriptionDate")
    private String subscriptionDate;

    @JsonProperty("subscriptionTypeCode")
    private String subscriptionTypeCode;

    @JsonProperty("archive")
    private Boolean archive;

    @JsonProperty("subscriberCode")
    private String subscriberCode;

    @JsonProperty("user")
    private String user;

    public CreateSubscription setReason(String reason) {
        this.reason = reason;
        return this;
    }

    public CreateSubscription setSubscriptionDate(String subscriptionDate) {
        this.subscriptionDate = subscriptionDate;
        return this;
    }

    public CreateSubscription setSubscriptionTypeCode(String subscriptionTypeCode) {
        this.subscriptionTypeCode = subscriptionTypeCode;
        return this;
    }

    public CreateSubscription setArchive(Boolean archive) {
        this.archive = archive;
        return this;
    }

    public CreateSubscription setSubscriberCode(String subscriberCode) {
        this.subscriberCode = subscriberCode;
        return this;
    }

    public CreateSubscription setUser(String user) {
        this.user = user;
        return this;
    }
}