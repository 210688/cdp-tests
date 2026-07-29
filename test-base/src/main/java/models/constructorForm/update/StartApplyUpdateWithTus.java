package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class StartApplyUpdateWithTus {

    private String tusFileGuid;

    @JsonProperty("applyUpdateSettings")
    private List<MetaObjectApplyUpdateSettingsDto> applyUpdateSettings;

}

class MetaObjectApplyUpdateSettingsDto {

    @JsonProperty("discriminator")
    private String discriminator;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("metaObjectPermissionsOptions")
    private MetaObjectPermissionsOptions metaObjectPermissionsOptions;

    @JsonProperty("forceNewSettings")
    private ForceNewSettings forceNewSettings;

    @JsonProperty("replaceLinkedByStored")
    private Boolean replaceLinkedByStored;

    @JsonProperty("shouldValidateSignatures")
    private Boolean shouldValidateSignatures;

}

class MetaObjectPermissionsOptions {
    @JsonProperty("addNewPermissions")
    private Boolean addNewPermissions;

    @JsonProperty("permissionsOptions")
    private String permissionsOptions;

    @JsonProperty("clearBeforeUpdate")
    private Boolean clearBeforeUpdate;

}

class ForceNewSettings {
    @JsonProperty("forceNew")
    private Boolean forceNew;

    @JsonProperty("newParentFolderSettings")
    private NewParentFolderSettings newParentFolderSettings;


}

class NewParentFolderSettings {

    @JsonProperty("parentId")
    private Integer parentId;

}


