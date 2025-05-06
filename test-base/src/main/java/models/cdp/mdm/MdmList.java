package models.cdp.mdm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record MdmList(
        @JsonProperty("MdmList") List<MdmListItem> mdmList
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MdmListItem(
            @JsonProperty("ou") String ou,
            @JsonProperty("displayName") String displayName,
            @JsonProperty("uid") String uid,
            @JsonProperty("title") String title,
            @JsonProperty("snils") String snils,
            @JsonProperty("mail") String mail,
            @JsonProperty("deleted") String deleted,
            @JsonProperty("lock") String lock
    ) {
    }
}