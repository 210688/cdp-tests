package config;

import org.aeonbits.owner.ConfigFactory;

public class ConfigHelper {

    private static AppConfig appconfig() {
        return ConfigFactory.newInstance()
                .create(AppConfig.class, System.getProperties());
    }

    private static AppConfigCdpV2 appConfigCdpV2() {
        return ConfigFactory.newInstance()
                .create(AppConfigCdpV2.class, System.getProperties());
    }

    private static WebConfig webConfig() {
        return ConfigFactory.newInstance()
                .create(WebConfig.class, System.getProperties());
    }

    public static ProjectConfig projectConfig() {
        return ConfigFactory.newInstance()
                .create(ProjectConfig.class, System.getProperties());
    }

    public static String getWebUrl() {
        return appconfig().webUrl();
    }

    public static String getWebUrlCdpV2() {
        return webConfig().authorizationUrlCdpV2();
    }

    public static String getWebUrlSudirCdpV2() {
        return webConfig().authorizationUrlSudirCdpV2();
    }

    public static String getMainPageUrlCdpV2() {
        return webConfig().mainPageUrlCdpV2();
    }

    public static String getWebUrlNavigatorCdp2() {
        return webConfig().navigatorCdp2();
    }

    public static String getFormAddingGuUrlCdp2() {
        return webConfig().formAddingGuUrlCdp2();
    }

    public static String getFormAddingGfUrlCdp2() {
        return webConfig().formAddingGfUrlCdp2();
    }

    public static String getFormGuRegisterUrlCdp2() {
        return webConfig().formGuRegisterUrlCdp2();
    }
    public static String getModellerUrlCdpV2() {
        return webConfig().modellerUrlCdpV2();
    }

    public static String getFormGfRegisterUrlCdp2() {
        return webConfig().formGfRegisterUrlCdp2();
    }

    public static String getWebSecureUrl() {
        return appconfig().webSecureUrl();
    }

    public static String getAuthorizationURL() {
        return appconfig().authorizationUrl();
    }

    public static String getApplicationUrl() {
        return webConfig().applicationUrl();
    }

    public static String getRemoteDriverUrl() {
        return webConfig().remoteDriverUrl();
    }

    public static String getClientSecret() {
        return appconfig().clientSecret();
    }

    public static String getEnvironment() {
        return appconfig().environment();
    }

    public static String getConstructorForm2ClientSecret() {
        return appConfigCdpV2().clientSecretCdpV2();
    }

    public static String getRealm() {
        return appConfigCdpV2().realm();
    }

    public static String getClientId() {
        return appConfigCdpV2().clientId();
    }

    public static String getDbUrl() {
        return appconfig().dbUrl();
    }
}

