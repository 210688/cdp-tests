package data.enums;

import lombok.Getter;

public enum  TestUser {
    SERVICE_USER(4),
    AUTH_USER(27);

    private final int userId;

    TestUser(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }
}
