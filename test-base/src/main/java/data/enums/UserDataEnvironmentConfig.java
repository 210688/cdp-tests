package data.enums;

import helpers.EnvironmentHelper;

import java.util.List;

public enum UserDataEnvironmentConfig {
    USER_DATA_PREPROD_CDP_2_0(
            "ecp_autotests",
            "test@krlb.ru",
            "ecp_autotests",
            null,
            null,
            null
    ),
    USER_DATA_PROD_CDP_2_0(
            "cdp_autotest",
            "test@krlb.ru",
            "cdp_autotest",
            null,
            null,
            null
    ),
    USER_DATA_BY_ID_PREPROD_CDP_2_0(
            "asdasd",
            "asdadasdasd",
            "adsds",
            "asdsa",
            "dsds",
            List.of("Эксция (ЭО)")
    ),

    USER_DATA_BY_ID_PROD_CDP_2(
            "asdasd",
            "asdadasdasd",
            "adsds",
            "asdsa",
            "dsds",
            List.of("Эксция (ЭО)")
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

    public static UserDataEnvironmentConfig getConfig() {
        return EnvironmentHelper.isPreprodCdpV2()
                ? USER_DATA_PREPROD_CDP_2_0
                : USER_DATA_PROD_CDP_2_0;
    }

    public static UserDataEnvironmentConfig getByIdConfig() {
        return EnvironmentHelper.isPreprodCdpV2()
                ? USER_DATA_PREPROD_CDP_2_0
                : USER_DATA_PROD_CDP_2_0;
    }
}
