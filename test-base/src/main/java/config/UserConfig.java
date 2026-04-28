package config;

import org.aeonbits.owner.Config;

import static org.aeonbits.owner.Config.LoadType.MERGE;

@Config.LoadPolicy(MERGE)
@Config.Sources({
        "classpath:config/users_${environment}.properties",
        "file:/opt/platform/config/users_${environment}.properties",
        "file:F:/Java_prj/cdp-tests-git-mos/test-base/src/main/resources/config/users_${environment}.properties"

})
public interface UserConfig extends Config {

    @Key("user${user.number}.login")
    String login();
    @Key("user${user.number}.password")
    String password();
    @Key("user${user.number}.phone")
    String phone();
}


