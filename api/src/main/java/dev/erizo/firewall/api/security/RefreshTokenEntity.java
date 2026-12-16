package dev.erizo.firewall.api.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A refresh token, stored only as its SHA-256 hash, with its agent, expiry and whether it was used up. */
@Entity
@Table(name = "refresh_token")
public class RefreshTokenEntity {

    @Id
    @Column(name = "token_hash", length = 64)
    private String id;

    @Column(name = "agent_id", nullable = false, length = 64)
    private String agentId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked;

    protected RefreshTokenEntity() {
    }

    public RefreshTokenEntity(String id, String agentId, Instant expiresAt) {
        this.id = id;
        this.agentId = agentId;
        this.expiresAt = expiresAt;
    }

    public String agentId() {
        return agentId;
    }

    /** Whether the token can still be traded at the given instant. */
    public boolean usableAt(Instant now) {
        return !revoked && now.isBefore(expiresAt);
    }

    public boolean revoked() {
        return revoked;
    }

    /** Uses the token up so it cannot be traded again. */
    public void revoke() {
        revoked = true;
    }
}
