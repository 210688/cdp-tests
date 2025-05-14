package models.cdp.reporter.shablon;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Main {

    @JsonProperty("regNumber")
    private String regNumber;

    @JsonProperty("userAccount")
    private String userAccount;

    @JsonProperty("objectName")
    private String objectName;
}