package models.constructorForm.update;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjectFormResponse{

    @JsonProperty("metaObjectSettings")
    private List<MetaObjectSettingsItem> metaObjectSettings;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;
}