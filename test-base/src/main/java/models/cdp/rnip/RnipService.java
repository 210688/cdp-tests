package models.cdp.rnip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RnipService {

    @JsonProperty("id")
    private String id;

    @JsonProperty("service")
    private Service service;

    public String getId() {
        return id;
    }

    public Service getService() {
        return service;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setService(Service service) {
        this.service = service;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Service {
        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("catalogId")
        private String catalogId;

        @JsonProperty("documentStatus")
        private String documentStatus;

        @JsonProperty("documentStatusDate") // Добавьте это поле
        private String documentStatusDate;

        @JsonProperty("isMunicipal") // Также это поле
        private Boolean isMunicipal;

        @JsonProperty("ServiceCategory") // И это поле
        private ServiceCategory serviceCategory;

        @JsonProperty("PaymentParameters") // Это тоже необходимо
        private ServiceCategory.PaymentParameters paymentParameters;

        public String getDocumentId() {
            return documentId;
        }

        public String getCatalogId() {
            return catalogId;
        }

        public String getDocumentStatus() {
            return documentStatus;
        }

        public String getDocumentStatusDate() {
            return documentStatusDate;
        }

        public Boolean getIsMunicipal() {
            return isMunicipal;
        }

        public ServiceCategory getServiceCategory() {
            return serviceCategory;
        }

        public ServiceCategory.PaymentParameters getPaymentParameters() {
            return paymentParameters;
        }

        public void setDocumentId(String documentId) {
            this.documentId = documentId;
        }

        public void setCatalogId(String catalogId) {
            this.catalogId = catalogId;
        }

        public void setDocumentStatus(String documentStatus) {
            this.documentStatus = documentStatus;
        }

        public void setDocumentStatusDate(String documentStatusDate) {
            this.documentStatusDate = documentStatusDate;
        }

        public void setIsMunicipal(Boolean isMunicipal) {
            this.isMunicipal = isMunicipal;
        }

        public void setServiceCategory(ServiceCategory serviceCategory) {
            this.serviceCategory = serviceCategory;
        }

        public void setPaymentParameters(ServiceCategory.PaymentParameters paymentParameters) {
            this.paymentParameters = paymentParameters;
        }
    }

    // Добавьте классы ServiceCategory и PaymentParameters в соответствии с JSON
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ServiceCategory {
        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;

        public String getCode() {
            return code;

        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PaymentParameters {
            @JsonProperty("descriptionSimpleParameterOrDescriptionComplexParameter")
            private List<DescriptionParameter> descriptionParameters;

            // Геттеры и сеттеры
        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class DescriptionParameter {
            @JsonProperty("DescriptionSimpleParameter")
            private DescriptionSimpleParameter descriptionSimpleParameter;

            // Геттеры и сеттеры
        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class DescriptionSimpleParameter {
            @JsonProperty("name")
            private String name;

            @JsonProperty("label")
            private String label;

            @JsonProperty("required")
            private Boolean required;
        }
    }
}
