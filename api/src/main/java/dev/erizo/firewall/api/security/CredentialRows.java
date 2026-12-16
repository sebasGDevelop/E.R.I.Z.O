package dev.erizo.firewall.api.security;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** The stored agent credentials. */
public interface CredentialRows extends JpaRepository<AgentCredentialEntity, String> {

    /** The credentials of the agent with the given lowercase alias. */
    Optional<AgentCredentialEntity> findByAliasKey(String aliasKey);
}
