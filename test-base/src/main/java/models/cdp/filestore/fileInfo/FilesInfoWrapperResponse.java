package models.cdp.filestore.fileInfo;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonDeserialize(using = FilesInfoDeserializer.class)
public class FilesInfoWrapperResponse {

    private List<FilesInfoListResponse> files;

    public FilesInfoWrapperResponse(List<FilesInfoListResponse> files) {
        this.files = files;
    }

    public void setFiles(List<FilesInfoListResponse> files) {
        this.files = files;
    }
}
