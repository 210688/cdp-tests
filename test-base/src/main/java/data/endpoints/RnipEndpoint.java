package data.endpoints;

import lombok.Getter;

@Getter
public enum RnipEndpoint {
    RNIP_CATALOG_ENDPOINT("rnip/catalog/"),
    RNIP_REQUEST_POOL_DOCUMENT("rnip/request-pool/document/"),
    RNIP_REQUEST_POOL_STAGE("rnip/request-pool/stage/GET_STATUS/"),
    RNIP_SERVICE_ID("rnip/service/"),
    RNIP_SERVICE_UPDATE("rnip/service/"),
    RNIP_REQUEST_POOL_UPDATE("rnip/request-pool/update/"),
    RNIP_REQUEST_POOL_RESEND("rnip/request-pool/resend/"),
    RNIP_CHARGE_CONTROLLER("rnip/charge/"),
    RNIP_PAYMENT_CONTROLLER("rnip/payment"),
    RNIP_PAYMENT_CHARGE_UIN("rnip/payment/charge/uin/"),
    RNIP_DISCOUNT_TYPE("rnip/discount/type/"),
    RNIP_QUITTANCE_TYPE("rnip/quittance/type/"),
    RNIP_PROFILES("rnip/profiles/"),
    RNIP_CHARGE_ID("rnip/charge/"),
    RNIP_QUITTANCE_ID("rnip/quittance/"),
    RNIP_CATALOG_SENDER("rnip/catalog/sender/"),
    RNIP_IDENTIFIER_SENDER("rnip/identifier/sender/304120/charge/num/undefined/bill/"),
    RNIP_CHARGE_ID_PAYMENTS("rnip/charge/"),
    RNIP_PAYMENT_ID("rnip/payment/"),
    RNIP_CATALOG_ID("rnip/catalog/"),
    RNIP_UPDATE_CHARGE_ID("rnip/charge/"),
    RNIP_INDENTIFIER_SENDER("rnip/identifier/"),
    RNIP_INDENTIFIER_SENDER_SERVICE("rnip/identifier/sender/"),
    RNIP_PATCH_QUITTANCE_ID("rnip/quittance/"),
    RNIP_CATALOG_UPDATE_CLEAR("rnip/catalog/"),
    RNIP_QUITTANCE_CREATE("rnip/quittance/create/"),
    RNIP_CHARGE_CREATE("rnip/charge/create/"),
    RNIP_PAYMENT_CREATE("rnip/payment/create/"),
    RNIP_SERVICE("rnip/service/"),
    RNIP_SERVICE_CREATE("rnip/service/create/"),
    RNIP_CRUD_DELETE("rnip/crud/delete/"),
    RNIP_CHARGE_ID_ACKNOWLEDGMENT("rnip/charge/"),
    RNIP_QUITTANCE_ID_EXPORT("rnip/quittance/"),
    RNIP_QUITTANCE("rnip/quittance/"),
    RNIP_QUITTANCE_CHARGE("rnip/quittance/charge/"),
    RNIP_QUITTANCE_RNIP_PAYMENT("rnip/quittance/rnip/payment/"),
    RNIP_QUITTANCE_PAYER("rnip/quittance/payer/"),
    RNIP_QUITTANCE_CHARGE_UIN("rnip/quittance/charge/uin/");

    private final String url;

    RnipEndpoint(String url) {
        this.url = url;
    }
}

