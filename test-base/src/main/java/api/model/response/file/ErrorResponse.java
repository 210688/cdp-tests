package api.model.response.file;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorResponse {

    private Map<String, List<String>> errors;


    public void setErrors(Map<String, List<String>> errors) {
        this.errors = errors;
    }
}
