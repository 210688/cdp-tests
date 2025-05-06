package models.cdp.solr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class CoresAndTypes {
    public List<ExtrasManagement> extras_management;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    public static class ExtrasManagement {
        public String id;
        public int deleted;
        public String code;
        public String name;
        public SystemCode systemCode;

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Getter
        public static class SystemCode {
            public String id;
            public int deleted;
            public String code;
            public String name;
            public String developer;
            public String url;
            public String bpmUrl;
        }
    }
}

