package models.dictionary.FileStructura;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ValuesItem{

    @JsonProperty("userLogin")
    private Object userLogin;

    @JsonProperty("geo")
    private Object geo;

    @JsonProperty("fileName")
    private String fileName;

    @JsonProperty("signs")
    private List<Object> signs;

    @JsonProperty("uploadDate")
    private String uploadDate;

    @JsonProperty("size")
    private Integer size;

    @JsonProperty("downloadLink")
    private String downloadLink;

    @JsonProperty("userName")
    private Object userName;

    @JsonProperty("fileId")
    private String fileId;

    @JsonProperty("exif")
    private Object exif;
}