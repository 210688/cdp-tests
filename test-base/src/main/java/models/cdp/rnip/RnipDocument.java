package models.cdp.rnip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record RnipDocument(
        @JsonProperty("RnipDocument") List<RnipIteam> rnipDocument
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RnipIteam(
            @JsonProperty("id") String id,
            @JsonProperty("docType") String docType,
            @JsonProperty("docId") String docId,
            @JsonProperty("prevRequestId") String prevRequestId,
            @JsonProperty("request") String request,
            @JsonProperty("actionId") String actionId,
            @JsonProperty("actionType") String actionType,
            @JsonProperty("sendingStage") String sendingStage,
            @JsonProperty("sendingStatus") String sendingStatus,
            @JsonProperty("systemCode") String systemCode,
            @JsonProperty("createDate") String createDate

    ) {
    }
}
