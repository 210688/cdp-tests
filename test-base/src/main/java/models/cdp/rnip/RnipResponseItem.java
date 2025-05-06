package models.cdp.rnip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class RnipResponseItem{
    private String request;
    private String actionType;
    private String sendingStage;
    private String sendingStatus;
    private String systemCode;
    private String docType;
    private String docId;
    private String prevRequestId;
    private String actionId;
    private String id;
    private String nodeId;
    private String createDate;
}
