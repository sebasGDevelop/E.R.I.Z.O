package dev.erizo.firewall.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface PlaytimeRows extends JpaRepository<PlaytimeEntity, String> {
}