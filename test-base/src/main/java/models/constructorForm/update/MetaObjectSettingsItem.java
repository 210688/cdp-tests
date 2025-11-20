package models.constructorForm.update;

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
public class MetaObjectSettingsItem{

    @JsonProperty("filter")
    private Filter filter;

    @JsonProperty("includePermissions")
    private Boolean includePermissions;

    @JsonProperty("includeDictionaryPermissions")
    private Boolean includeDictionaryPermissions;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("includeDictionaryElementsPermissions")
    private Boolean includeDictionaryElementsPermissions;

    @JsonProperty("discriminator")
    private String discriminator;
}