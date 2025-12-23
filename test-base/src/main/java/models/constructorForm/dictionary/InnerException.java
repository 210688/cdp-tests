package models.constructorForm.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InnerException{

    @JsonProperty("Message")
    private String message;

    @JsonProperty("RemoteStackTraceString")
    private Object remoteStackTraceString;

    @JsonProperty("InnerException")
    private Object innerException;

    @JsonProperty("Data")
    private Data data;

    @JsonProperty("WatsonBuckets")
    private Object watsonBuckets;

    @JsonProperty("RemoteStackIndex")
    private Integer remoteStackIndex;

    @JsonProperty("ExceptionMethod")
    private Object exceptionMethod;

    @JsonProperty("HelpURL")
    private Object helpURL;

    @JsonProperty("Source")
    private String source;

    @JsonProperty("$type")
    private String type;

    @JsonProperty("StackTraceString")
    private String stackTraceString;

    @JsonProperty("HResult")
    private Integer hResult;

    @JsonProperty("ClassName")
    private String className;

    @JsonProperty("ConstraintName")
    private Object constraintName;

    @JsonProperty("Hint")
    private Object hint;

    @JsonProperty("InternalQuery")
    private Object internalQuery;

    @JsonProperty("InvariantSeverity")
    private String invariantSeverity;

    @JsonProperty("DataTypeName")
    private Object dataTypeName;

    @JsonProperty("Position")
    private Integer position;

    @JsonProperty("Severity")
    private String severity;

    @JsonProperty("MessageText")
    private String messageText;

    @JsonProperty("Routine")
    private String routine;

    @JsonProperty("Line")
    private String line;

    @JsonProperty("TableName")
    private Object tableName;

    @JsonProperty("ColumnName")
    private Object columnName;

    @JsonProperty("InternalPosition")
    private Integer internalPosition;

    @JsonProperty("SqlState")
    private String sqlState;

    @JsonProperty("Where")
    private Object where;

    @JsonProperty("File")
    private String file;

    @JsonProperty("Detail")
    private Object detail;

    @JsonProperty("SchemaName")
    private Object schemaName;
}