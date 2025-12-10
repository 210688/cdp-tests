package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BackendErrorResponse {

    @JsonProperty("Message")
    private String message;

    @JsonProperty("ClassName")
    private String className;

    @JsonProperty("InnerException")
    private InnerException innerException;

    @JsonProperty("Data")
    private Object data;

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InnerException {
        @JsonProperty("Message")
        private String message;

        @JsonProperty("ClassName")
        private String className;

        @JsonProperty("Data")
        private ExceptionData data;

        @JsonProperty("$type")
        private String type;
    }

    @Getter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExceptionData {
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

        @JsonProperty("$type")
        private String type;
    }
}