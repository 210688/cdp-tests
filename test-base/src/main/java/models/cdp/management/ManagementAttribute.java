package models.cdp.management;

import io.qameta.allure.internal.shadowed.jackson.annotation.JsonIgnoreProperties;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementAttribute {
    @JsonProperty("id")
    private String id;
    @JsonProperty("access")
    private ManagementDocument access;

    public ManagementAttribute setId(String id) {
        this.id = id;
        return this;
    }

    public ManagementAttribute setAccess(ManagementDocument access) {
        this.access = access;
        return this;
    }

}
