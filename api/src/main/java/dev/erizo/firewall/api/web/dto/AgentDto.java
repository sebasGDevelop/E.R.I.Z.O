package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.AgentProfile;
import java.time.Instant;

/** A registered agent as the API shows it. */
public record AgentDto(String id, String alias, String group, Instant createdAt) {

    /** The agent's public fields. */
    public static AgentDto from(AgentProfile agent) {
        return new AgentDto(agent.id(), agent.alias(), agent.group(), agent.createdAt());
    }
}