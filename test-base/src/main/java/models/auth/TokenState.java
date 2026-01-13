package models.auth;

import models.auth.TokenResponse;

public record TokenState(
        String accessToken,
        long accessExpMs,
        String refreshToken,
        long refreshExpMs
) {
    private static final long SKEW_MS = 20_000; // запас 20 секунд

    public boolean isAccessValid(long nowMs) {
        return accessToken != null && nowMs < (accessExpMs - SKEW_MS);
    }

    public boolean isRefreshValid(long nowMs) {
        return refreshToken != null && nowMs < (refreshExpMs - SKEW_MS);
    }

    public static TokenState from(TokenResponse tr, long nowMs) {
        return new TokenState(
                tr.getAccessToken(),
                nowMs + tr.getExpiresIn() * 1000L,
                tr.getRefreshToken(),
                nowMs + tr.getRefreshExpiresIn() * 1000L
        );
    }
}
