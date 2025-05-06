package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;


import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(
        List<UserProfileItem> userProfiles
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfileItem(
            String id,
            String idDoc,
            String docType,
            String dateEdit,
            String userName,
            JsonOnInsert jsonOnInsert, // корректный тип
            String notes
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JsonOnInsert(
            String id,
            UserProfileDetails userprofile
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfileDetails(
            String login,
            String documentId,
            String departmentCode
    ) {}
}