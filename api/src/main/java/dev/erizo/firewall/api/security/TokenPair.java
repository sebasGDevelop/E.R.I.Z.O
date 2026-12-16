package dev.erizo.firewall.api.security;

/** An access token, the refresh token that renews it and the agent both belong to. */
public record TokenPair(String agentId, String accessToken, String refreshToken, long expiresInSeconds) {
}
