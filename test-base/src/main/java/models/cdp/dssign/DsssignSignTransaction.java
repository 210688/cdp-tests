package models.cdp.dssign;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DsssignSignTransaction {

    @JsonProperty("documentInfo")
    private String documentInfo;

    @JsonProperty("requestType")
    private String requestType;

    @JsonProperty("attachmentType")
    private String attachmentType;

    @JsonProperty("transactionTokenId")
    private String transactionTokenId;

    @JsonProperty("refId")
    private String refId;

    @JsonProperty("signType")
    private String signType;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("contentType")
    private String contentType;

    @JsonProperty("status")
    private String status;

    @JsonProperty("username")
    private String username;
}