package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:config/${environment}.properties",
        "file:/opt/platform/config/${environment}.properties",
})

public interface AppConfig extends Config {

    @Key("authorization.url")
    String authorizationUrl();

    @Key("web.url.cdp2")
    String webUrlCdp2();

    @Key("application.url")
    String applicationUrl();

    @Key("web.url")
    String webUrl();

    @Key("web.secure.url")
    String webSecureUrl();

    @Key("client.secret")
    String clientSecret();

    @Key("client.secret.ecp")
    String clientSecretEcp();

    @Key("environment")
    String environment();

    @Key("db.url")
    String dbUrl();
    @Key("db.url1")
    String db1Url1();

}
