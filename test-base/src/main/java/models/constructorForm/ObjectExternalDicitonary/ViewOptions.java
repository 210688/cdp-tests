package models.constructorForm.ObjectExternalDicitonary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class ViewOptions {
    private Object limit;
    private List<Object> filteringAttributes;
    private String filtersJoin;
    private boolean disableRefreshWhenParameterChanged;
    private Object disabledEvents;
    private Object gridComponent;
}