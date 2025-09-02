package data.enums;

import lombok.Getter;

@Getter
public enum  TestUser {
    SERVICE_USER(4),
    SERVICE_USER_CDP_V2(1),
    AUTH_USER(27),
    CDP_TEST72(72),

    LCS_USER(12);

    private final int userId;

    TestUser(int userId) {
        this.userId = userId;
    }

}
