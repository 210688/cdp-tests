package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:webConfig/${environment}.properties",
})

public interface WebConfig extends Config {

    @Key("authorization.url.cdp2")
    String authorizationUrlCdp2();
    @Key("form.adding.gu.url.cdp2")
    String formAddingGuUrlCdp2();
}
