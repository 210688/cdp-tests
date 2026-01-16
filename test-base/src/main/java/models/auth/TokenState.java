package models.auth;

import models.auth.TokenResponse;

public class TokenState {

    private final String accessToken;
    private final long accessExpMs;

    private final String refreshToken;
    private final long refreshExpMs;

    public TokenState(String accessToken, long accessExpMs, String refreshToken, long refreshExpMs) {
        this.accessToken = accessToken;
        this.accessExpMs = accessExpMs;
        this.refreshToken = refreshToken;
        this.refreshExpMs = refreshExpMs;
    }

    public static TokenState from(TokenResponse tr, long nowMs) {
        return new TokenState(
                tr.getAccessToken(),
                nowMs + tr.getExpiresIn() * 1000L,
                tr.getRefreshToken(),
                nowMs + tr.getRefreshExpiresIn() * 1000L
        );
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public boolean isAccessValid(long nowMs, long tokenExpiryBufferMs) {
        return accessToken != null && nowMs < (accessExpMs - tokenExpiryBufferMs);
    }

    public boolean isRefreshValid(long nowMs, long tokenExpiryBufferMs) {
        return refreshToken != null && nowMs < (refreshExpMs - tokenExpiryBufferMs);
    }

    /** Сбрасыаем только access (refresh оставим) */
    public TokenState invalidateAccess() {
        return new TokenState(null, 0, this.refreshToken, this.refreshExpMs);
    }
}
