package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:webConfig/${environment}.properties",
})

public interface UrlConfig extends Config {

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
}
