package dev.erizo.firewall.api.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The password hash an agent logs in with, found by the lowercase alias. */
@Entity
@Table(name = "agent_credential")
public class AgentCredentialEntity {

    @Id
    @Column(name = "agent_id", length = 64)
    private String agentId;

    @Column(name = "alias_key", nullable = false, unique = true, length = 20)
    private String aliasKey;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    protected AgentCredentialEntity() {
    }

    public AgentCredentialEntity(String agentId, String aliasKey, String passwordHash) {
        this.agentId = agentId;
        this.aliasKey = aliasKey;
        this.passwordHash = passwordHash;
    }

    public String agentId() {
        return agentId;
    }

    public String passwordHash() {
        return passwordHash;
    }
}
