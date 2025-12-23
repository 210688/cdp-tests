package models.constructorForm.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageForCreateDictionaryResponse{

    @JsonProperty("Message")
    private String message;

    @JsonProperty("RemoteStackTraceString")
    private Object remoteStackTraceString;

    @JsonProperty("InnerException")
    private InnerException innerException;

    @JsonProperty("Data")
    private Object data;

    @JsonProperty("WatsonBuckets")
    private Object watsonBuckets;

    @JsonProperty("RemoteStackIndex")
    private Integer remoteStackIndex;

    @JsonProperty("ExceptionMethod")
    private Object exceptionMethod;

    @JsonProperty("StatusCode")
    private Integer statusCode;

    @JsonProperty("HelpURL")
    private Object helpURL;

    @JsonProperty("Source")
    private String source;

    @JsonProperty("StackTraceString")
    private String stackTraceString;

    @JsonProperty("HResult")
    private Integer hResult;

    @JsonProperty("ClassName")
    private String className;

    @JsonProperty("ShowMessage")
    private Boolean showMessage;
}