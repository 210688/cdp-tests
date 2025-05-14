package models.cdp.solr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ExtrasManagement {
    private List<ExtraManagementItem> extrasManagement;

    public List<ExtraManagementItem> getExtrasManagement() {
        return extrasManagement;
    }

    public void setExtrasManagement(List<ExtraManagementItem> extrasManagement) {
        this.extrasManagement = extrasManagement;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    public static class ExtraManagementItem {
        private UUID id;
        private int deleted;
        private String code;
        private String name;
        private SystemCode systemCode;
    }
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    public static class SystemCode {
        private UUID id;
        private int deleted;
        private String code;
        private String name;
        private String developer;
        private String url;
        private String bpmUrl;

    }
}