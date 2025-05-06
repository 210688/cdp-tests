package models.cdp.filestore.sign.attributes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class SignAttrResponseItem{

    @JsonProperty("dateCreated")
    private String dateCreated;

    @JsonProperty("dateLastModified")
    private String dateLastModified;

    @JsonProperty("size")
    private Integer size;

    @JsonProperty("versionSeriesId")
    private String versionSeriesId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private String id;

    @JsonProperty("mimeType")
    private String mimeType;

    @JsonProperty("attrs")
    private Attrs attrs;

    public SignAttrResponseItem setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
        return this;
    }

    public SignAttrResponseItem setDateLastModified(String dateLastModified) {
        this.dateLastModified = dateLastModified;
        return this;
    }

    public SignAttrResponseItem setSize(Integer size) {
        this.size = size;
        return this;
    }

    public SignAttrResponseItem setVersionSeriesId(String versionSeriesId) {
        this.versionSeriesId = versionSeriesId;
        return this;
    }

    public SignAttrResponseItem setName(String name) {
        this.name = name;
        return this;
    }

    public SignAttrResponseItem setId(String id) {
        this.id = id;
        return this;
    }

    public SignAttrResponseItem setMimeType(String mimeType) {
        this.mimeType = mimeType;
        return this;
    }

    public SignAttrResponseItem setAttrs(Attrs attrs) {
        this.attrs = attrs;
        return this;
    }
}