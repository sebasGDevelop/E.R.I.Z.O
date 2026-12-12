package dev.erizo.firewall.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface WaveRows extends JpaRepository<WaveEntity, Long> {

    List<WaveEntity> findByMapIdOrderByWaveNumberAsc(String mapId);
}