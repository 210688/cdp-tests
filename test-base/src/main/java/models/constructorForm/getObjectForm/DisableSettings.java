package models.constructorForm.getObjectForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DisableSettings {
    private Integer disangRuleId;
    private Integer copressionId;
    private List<Integer> exceptionControlIds;
}
