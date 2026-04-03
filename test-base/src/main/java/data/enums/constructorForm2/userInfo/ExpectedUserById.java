package data.enums.constructorForm2.userInfo;

import java.util.List;

import static helpers.EnvironmentHelper.isPreprodCdpV2;

public enum ExpectedUserById {

    PREPROD(
            "check_user_from_autotest",
            "testuser@test.ru",
            "Иванов Иван",
            "Иванов",
            "Иван",
            List.of("NEW_USER")
    ),
    PROD(
            "check_user_from_autotest",
            "autotest@krlb.ru",
            "Иванов Иван",
            "Иванов",
            "Иван",
            List.of("NEW_USER")
    );

    public final String username;
    public final String email;
    public final String displayName;
    public final String firstName;
    public final String lastName;
    public final List<String> roles;

    ExpectedUserById(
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
    public static ExpectedUserById currentUserById() {
        return isPreprodCdpV2()
                ? PREPROD
                : PROD;
    }
}
