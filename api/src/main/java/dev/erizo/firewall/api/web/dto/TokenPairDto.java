package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.security.TokenPair;

/** A token pair on the wire. */
public record TokenPairDto(String agentId, String accessToken, String refreshToken, long expiresIn) {

    /** The wire form of a token pair. */
    public static TokenPairDto from(TokenPair tokens) {
        return new TokenPairDto(tokens.agentId(), tokens.accessToken(), tokens.refreshToken(),
                tokens.expiresInSeconds());
    }
}
