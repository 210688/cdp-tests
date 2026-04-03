package data.enums.constructorForm2.userInfo;

import static helpers.EnvironmentHelper.isPreprodCdpV2;

public enum ExpectedUserByLogin {

    PREPROD(
            "Тестовый Автотесты",
            "ecp_autotests",
            "Тестовый",
            "Автотесты",
            "test@krlb.ru"
    ),
    PROD(
            "Тестовый Автотесты",
            "cdp_autotest",
            "Тестовый",
            "Автотесты",
            "test@krlb.ru"
    );

    public final String username;
    public final String login;
    public final String givenName;
    public final String familyName;
    public final String email;

    ExpectedUserByLogin(
            String username,
            String login,
            String givenName,
            String familyName,
            String email
    ) {
        this.username = username;
        this.login = login;
        this.givenName = givenName;
        this.familyName = familyName;
        this.email = email;
    }

    /**
     * Получить конфигурацию для текущей среды (прод или препрод).
     */
    public static ExpectedUserByLogin currentUserByLogin() {
        return isPreprodCdpV2()
                ? PREPROD
                : PROD;
    }
}
