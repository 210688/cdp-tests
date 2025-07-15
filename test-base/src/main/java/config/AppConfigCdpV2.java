package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:config/${environment}.properties",
        "file:/opt/platform/config/${environment}.properties",
})

public interface AppConfigCdpV2 extends Config {

    @Key("client.secret.cdpV2")
    String clientSecretCdpV2();

    @Key("environment")
    String environment();

    @Key("realm")
    String realm();

    @Key("client.id")
    String clientId();
}
