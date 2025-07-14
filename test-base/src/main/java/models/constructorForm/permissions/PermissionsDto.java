package models.constructorForm.permissions;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class PermissionsDto {

    @JsonProperty("PermissionsDto")
    private List<PermissionsDtoItem> permissionsDto;
}