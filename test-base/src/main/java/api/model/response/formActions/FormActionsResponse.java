package api.model.response.formActions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FormActionsResponse {
    private String guid;
    private String code;
    private int id;
    private String name;

}
