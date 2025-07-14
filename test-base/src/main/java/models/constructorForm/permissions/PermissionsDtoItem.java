package models.constructorForm.permissions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PermissionsDtoItem {
    @JsonProperty("subjectId")
    private String subjectId;
    @JsonProperty("permissionObject")
    private PermissionObject permissionObject;
    @JsonProperty("permissions")
    private String permissions;
}