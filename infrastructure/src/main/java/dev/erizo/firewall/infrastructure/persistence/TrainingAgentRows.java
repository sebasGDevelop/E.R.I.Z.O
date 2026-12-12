package dev.erizo.firewall.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface TrainingAgentRows extends JpaRepository<TrainingAgentEntity, Long> {

    List<TrainingAgentEntity> findByMapId(String mapId);
}