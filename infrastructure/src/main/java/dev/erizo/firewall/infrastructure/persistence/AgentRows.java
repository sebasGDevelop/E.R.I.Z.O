package dev.erizo.firewall.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface AgentRows extends JpaRepository<AgentEntity, String> {

    boolean existsByAliasKey(String aliasKey);
}