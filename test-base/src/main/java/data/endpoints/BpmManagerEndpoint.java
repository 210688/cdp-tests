package data.endpoints;

public enum BpmManagerEndpoint {

    BPM_MANAGER_APPREGISTRY_FORBP("app/sys/bpm-manager/appregistry/forBP/");
    private final String url;

    BpmManagerEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
