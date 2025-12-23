package models.constructorForm.dictionary;

import com.fasterxml.jackson.annotation.JsonProperty;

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