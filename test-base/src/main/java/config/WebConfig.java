package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:webConfig/${environment}.properties",
})

public interface WebConfig extends Config {

    @Key("authorization.url.cdpV2")
    String authorizationUrlCdpV2();
}
