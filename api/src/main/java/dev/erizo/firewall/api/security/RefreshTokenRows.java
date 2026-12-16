package dev.erizo.firewall.api.security;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** The stored refresh tokens. */
public interface RefreshTokenRows extends JpaRepository<RefreshTokenEntity, String> {

    /** Every refresh token issued to the agent. */
    List<RefreshTokenEntity> findByAgentId(String agentId);
}
