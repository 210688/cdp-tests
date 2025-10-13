package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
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