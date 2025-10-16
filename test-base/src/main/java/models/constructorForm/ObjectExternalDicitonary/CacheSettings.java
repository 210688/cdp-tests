package models.constructorForm.ObjectExternalDicitonary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class CacheSettings {
    private int expirationMinutes;
    private boolean explicitRefresh;
}