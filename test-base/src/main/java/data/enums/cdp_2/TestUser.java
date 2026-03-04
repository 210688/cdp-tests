package data.enums.cdp_2;

import lombok.Getter;

@Getter
public enum  TestUser {
    SERVICE_USER(73),
    SERVICE_USER_CDP_V2(1),
    AUTH_USER(74),
    CDP_TEST72(72),
    LCS_USER(12),
    FILESTORAGE_USER_CDP_V2(5);

    private final int userId;

    TestUser(int userId) {
        this.userId = userId;
    }

}
