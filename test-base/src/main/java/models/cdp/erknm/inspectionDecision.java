package models.cdp.erknm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record inspectionDecision(
        @JsonProperty("inspectionDecision") InspectionDecision inspectionDecision
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InspectionDecision(
            @JsonProperty("erknmInfo") ErknmInfo erknmInfo
    ) {
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record ErknmInfo(
                @JsonProperty("erknmSendStatus") ErknmSendStatus erknmSendStatus,
                @JsonProperty("taskNumber") String taskNumber,
                @JsonProperty("erknmDate") String erknmDate
        ) {
        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record ErknmSendStatus(
                @JsonProperty("code") String code,
                @JsonProperty("name") String name
        ) {
        }
    }
}
