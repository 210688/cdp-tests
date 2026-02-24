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

    @Key("form.adding.gf.url.cdp2")
    String formAddingGfUrlCdp2();

    @Key("form.gu.register.url.cdp2")
    String formGuRegisterUrlCdp2();

    @Key("form.gf.register.url.cdp2")
    String formGfRegisterUrlCdp2();

    @Key("form.registers.url.cdp2")
    String formRegistersUrlCdp2();

    @Key("form.actions.url.cdp2")
    String formActionsUrlCdp2();

    @Key("navigator.cdp2")
    String navigatorCdp2();

    @Key("authorization.url.cdpV2")
    String authorizationUrlCdpV2();

    @Key("authorization.sudir.cdpV2")
    String authorizationUrlSudirCdpV2();

    @Key("modeller.url.cdpV2")
    String modellerUrlCdpV2();

    @Key("main.page.url.cdpV2")
    String mainPageUrlCdpV2();

    @Key("application.url")
    String applicationUrl();

    @Key("remote.driver.url")
    String remoteDriverUrl();
}
