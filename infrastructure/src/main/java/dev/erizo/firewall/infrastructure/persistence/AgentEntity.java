package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.AgentProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/** A registered agent row; the lowercased alias is unique so aliases never clash by case. */
@Entity
@Table(name = "agents",
        uniqueConstraints = @UniqueConstraint(name = AgentEntity.ALIAS_CONSTRAINT, columnNames = "alias_key"))
class AgentEntity {

    static final String ALIAS_CONSTRAINT = "uk_agents_alias";

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 20)
    private String alias;

    @Column(name = "alias_key", nullable = false, length = 20)
    private String aliasKey;

    @Column(name = "group_name", length = 20)
    private String groupName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AgentEntity() {
    }

    static AgentEntity from(AgentProfile agent) {
        AgentEntity entity = new AgentEntity();
        entity.id = agent.id();
        entity.alias = agent.alias();
        entity.aliasKey = agent.aliasKey();
        entity.groupName = agent.group();
        entity.createdAt = agent.createdAt();
        return entity;
    }

    AgentProfile toProfile() {
        return new AgentProfile(id, alias, groupName, createdAt);
    }
}
