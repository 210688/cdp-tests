package models.constructorForm.getObjectForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServerModel {
    private Integer id;
    private String name;
    private String code;
    private EntrySettings entrySettings;
    private List<Object> uiSources;
    private List<EntryDataSource> entryDataSources;
}
