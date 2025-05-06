package data.endpoints;

import lombok.Getter;

@Getter
public enum EtpEndpoint {

    ETP_CRUD_FIND("app/sys/etp/crud/find/");
    private final String url;

    EtpEndpoint(String url) {
        this.url = url;
    }
}

