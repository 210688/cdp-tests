package models.constructorForm.update;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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