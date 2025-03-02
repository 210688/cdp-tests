package config;

import org.aeonbits.owner.ConfigFactory;

public class ConfigHelper {

    private static AppConfig appconfig() {
        return ConfigFactory.newInstance()
                .create(AppConfig.class, System.getProperties());
    }

    public static String getWebUrl() {
        return appconfig().webUrl();
    }

    public static String getWebSecureUrl() {
        return appconfig().webSecureUrl();
    }

    public static String getAuthorizationURL() {
        return appconfig().authorizationUrl();
    }

    public static String getApplicationUrl() {
        return appconfig().applicationUrl();
    }

    public static String getClientSecret() {
        return appconfig().clientSecret();
    }

    public static String getEnvironment() {
        return appconfig().environment();
    }

    public static String getClientSecretEcp() {
        return appconfig().clientSecretEcp();
    }

    public static String getAuthorizationUrlEcp() {
        return appconfig().authorizationUrlEcp();
    }
}

