package models.constructorForm.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Data{

    @JsonProperty("$type")
    private String type;

    @JsonProperty("Line")
    private String line;

    @JsonProperty("InvariantSeverity")
    private String invariantSeverity;

    @JsonProperty("SqlState")
    private String sqlState;

    @JsonProperty("Severity")
    private String severity;

    @JsonProperty("MessageText")
    private String messageText;

    @JsonProperty("Routine")
    private String routine;

    @JsonProperty("File")
    private String file;
}