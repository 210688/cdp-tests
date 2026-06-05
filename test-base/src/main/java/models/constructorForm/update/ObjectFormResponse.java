package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObjectFormResponse{

    @JsonProperty("metaObjectSettings")
    private List<MetaObjectSettingsItem> metaObjectSettings;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;
}