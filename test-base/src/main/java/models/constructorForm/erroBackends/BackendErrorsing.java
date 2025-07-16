package models.constructorForm.erroBackends;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BackendErrorsing {

    @JsonProperty("Message")
    private String message;

    @JsonProperty("ClassName")
    private String className;

    @JsonProperty("InnerException")
    private InnerException innerException;

    @JsonProperty("Data")
    private Object data;
}