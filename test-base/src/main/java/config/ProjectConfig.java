package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({"system:properties"})

public interface ProjectConfig extends Config {

    @Key("environment")
    String environment();

    @Key("remote.driver.url")
    @DefaultValue("")
    String remoteDriverUrl();

    @Key("browser.name")
    @DefaultValue("chrome")
    String browserName();

    @Key("browser.version")
    //@Config.DefaultValue("")
    String browserVersion();

    @Key("browser.size")
    @DefaultValue("1280x1024")
    String browserSize();

    @Key("threads")
    @DefaultValue("2")
    Integer threads();
}
