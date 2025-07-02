package data.enums;

import lombok.Getter;

@Getter
public enum  TestUser {
    SERVICE_USER(4),
    AUTH_USER(27),
    LCS_USER(12);

    private final int userId;

    TestUser(int userId) {
        this.userId = userId;
    }

}
