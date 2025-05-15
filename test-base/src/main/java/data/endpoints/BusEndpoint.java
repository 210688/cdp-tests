package data.endpoints;

import lombok.Getter;

public enum BusEndpoint {
    BUS_ENDPOINT("app/sys/bus"),
    BUS_NOTIFICATION_REGISTER("app/sys/bus/v2/notification/register"),
    BUS_V2_NOTIFICATION_REGISTER("app/sys/bus/v2/notification/register/"),
    BUS_V2_NOTIFICATION_UPDATE("app/sys/bus/v2/notification/update/"),
    BUS_V1_ASYNC_BUS("app/sys/bus/v1/asyncbus/"),
    BUS_CONTROLLER_V2("app/sys/bus/v2/asyncbus/");

    private final String url;

    BusEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
