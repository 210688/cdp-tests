package models.constructorForm.validateShema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ValidationInfo{

    @JsonProperty("needGetPivotModel")
    private Boolean needGetPivotModel;

    @JsonProperty("discriminator")
    private String discriminator;
}