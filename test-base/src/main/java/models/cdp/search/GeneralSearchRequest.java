package models.cdp.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@Data
public class GeneralSearchRequest {
    private String common;
    private List<String> fieldList;
    private List<String> filterQuery;
    private String groupResultBy;
    private String jsonFacet;
    private int page;
    private int pageSize;
    private String query;
    private String sort;
    private List<String> types;
}
