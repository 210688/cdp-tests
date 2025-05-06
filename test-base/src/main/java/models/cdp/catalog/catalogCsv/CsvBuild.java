package models.cdp.catalog.catalogCsv;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CsvBuild {

    @JsonProperty("sourceCode")
    private String sourceCode;

    @JsonProperty("catalogCode")
    private int catalogCode;

    @JsonProperty("id")
    private String id;

    @JsonProperty("dateCreate")
    private String dateCreate;

    public String getSourceCode(){
        return sourceCode;
    }

    public int getCatalogCode(){
        return catalogCode;
    }

    public String getId(){
        return id;
    }

    public String getDateCreate(){
        return dateCreate;
    }
}