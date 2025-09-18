package models.constructorForm.validateShema;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ValidateSchema {

    @JsonProperty("isValid")
    private Boolean isValid;


    @JsonProperty("validationInfo")
    private ValidationInfo validationInfo;

    @JsonProperty("messages")
    private List<Object> messages;

    @JsonProperty("status")
    private String status;

    public Boolean getValid() {
        return isValid;
    }
}