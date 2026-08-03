package data.endpoints;

import lombok.Getter;

@Getter
public enum BpmManagerEndpoint {

    BPM_MANAGER_APPREGISTRY_FORBP("app/sys/bpm-manager/appregistry/forBP/"),

    BPM_MANAGER_BPMYTASKS("app/sys/bpm-manager/bpmytasks/recompile/apgr"),

    BPM_MANAGER_APPREGISTRY_ALL("app/sys/bpm-manager/appregistry/all");
    private final String url;

    BpmManagerEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}

