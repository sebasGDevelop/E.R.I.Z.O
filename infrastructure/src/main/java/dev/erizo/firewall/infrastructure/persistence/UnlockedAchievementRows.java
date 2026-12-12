package dev.erizo.firewall.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface UnlockedAchievementRows extends JpaRepository<UnlockedAchievementEntity, Long> {

    List<UnlockedAchievementEntity> findByAgentIdOrderByUnlockedAtAscIdAsc(String agentId);
}