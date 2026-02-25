package data.enums;

import java.util.List;

import static helpers.EnvironmentHelper.isPreprodCdpV2;

public enum UserDataEnvironmentConfig {

    USER_DATA_PREPROD_CDP_2_0(
            "cdp_autotest",
            "autotest@krlb.ru",
            "Пользователь Автотест",
            "Пользователь",
            "Автотест",
            List.of("Эксплуатирующая организация (ЭО)")
    ),
    USER_DATA_PROD_CDP_2_0(
            "cdp_autotest",
            "test@krlb.ru",
            "cdp_autotest",
            "cdp_autotest",
            "",
            List.of("Эксплуатирующая организация (ЭО)")
    );

    public final String username;
    public final String email;
    public final String displayName;
    public final String firstName;
    public final String lastName;
    public final List<String> roles;

    UserDataEnvironmentConfig(
            String username,
            String email,
            String displayName,
            String firstName,
            String lastName,
            List<String> roles
    ) {
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles = roles;
    }

    /**
     * Получить конфигурацию для текущей среды (прод или препрод).
     */
    public static UserDataEnvironmentConfig getEnvironmentUser() {
        return isPreprodCdpV2()
                ? USER_DATA_PREPROD_CDP_2_0
                : USER_DATA_PROD_CDP_2_0;
    }
}
