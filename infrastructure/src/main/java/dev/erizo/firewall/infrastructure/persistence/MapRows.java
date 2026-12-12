package dev.erizo.firewall.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface MapRows extends JpaRepository<MapEntity, String> {

    List<MapEntity> findAllByOrderByIdAsc();
}