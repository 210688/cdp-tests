/*package models.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.io.File;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Builder
public class FileUploadDto {

    private Integer elementId;
    private Integer attributeId;
    private String metaObjectType;
    private String discriminator;
    private Integer metaObjectId;

    @JsonIgnore
    private File formFile;
}*/
//TODO DEPRECATED