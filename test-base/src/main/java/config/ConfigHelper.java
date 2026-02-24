package config;

import org.aeonbits.owner.ConfigFactory;
import org.aeonbits.owner.Factory;


/**
 * Централизованный доступ к конфигурации.
 *
 * <p>Конфиги кешируются и создаются один раз на JVM, чтобы:</p>
 * <ul>
 *   <li>не создавать новые инстансы на каждый вызов</li>
 *   <li>облегчаем отладку и стабильность</li>
 * </ul>
 */
public final class ConfigHelper {

    private ConfigHelper() {
    }

    /**
     * Кешируем конфиги.
     */
    private static final class Holder {

        private static final Factory FACTORY = ConfigFactory.newInstance();

        private static final AppConfig APP =
                FACTORY.create(AppConfig.class, System.getProperties());

        private static final AppConfigCdpV2 APP_CDP_V2 =
                FACTORY.create(AppConfigCdpV2.class, System.getProperties());

        private static final WebConfig WEB =
                FACTORY.create(WebConfig.class, System.getProperties());

        private static final ProjectConfig PROJECT =
                FACTORY.create(ProjectConfig.class, System.getProperties());
    }

    public static WebConfig webConfig() {
        return Holder.WEB;
    }

    public static ProjectConfig projectConfig() {
        return Holder.PROJECT;
    }

    private static AppConfig appConfig() {
        return Holder.APP;
    }

    private static AppConfigCdpV2 appConfigCdpV2() {
        return Holder.APP_CDP_V2;
    }

    public static String getWebUrl() {
        return appConfig().webUrl();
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
        return appConfig().webSecureUrl();
    }

    public static String getAuthorizationURL() {
        return appConfig().authorizationUrl();
    }

    public static String getApplicationUrl() {
        return webConfig().applicationUrl();
    }

    public static String getRemoteDriverUrl() {
        return webConfig().remoteDriverUrl();
    }

    public static String getClientSecret() {
        return appConfig().clientSecret();
    }

    public static String getEnvironment() {
        return appConfig().environment();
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
        return appConfig().dbUrl();
    }
}