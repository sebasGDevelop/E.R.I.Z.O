package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.MatchMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface MatchRows extends JpaRepository<MatchEntity, String> {

    Optional<MatchEntity> findByAgentIdAndIdempotencyKey(String agentId, String idempotencyKey);

    List<MatchEntity> findByAgentIdOrderByPlayedOnAscIdAsc(String agentId);

    List<MatchEntity> findByMapId(String mapId);

    boolean existsByAgentIdAndModeAndPlayedOn(String agentId, MatchMode mode, LocalDate playedOn);
}