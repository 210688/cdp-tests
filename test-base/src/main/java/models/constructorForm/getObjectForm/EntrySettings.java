package models.constructorForm.getObjectForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EntrySettings {
    private Boolean disOfUnsavedData;
    private DisableSettings disabgSettings;
    private ControlsDisableSettings controlsDisableSettings;
}
