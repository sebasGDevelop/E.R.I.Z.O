package dev.erizo.firewall.application;

import dev.erizo.firewall.community.AgentProfile;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Agents kept in memory, for tests. */
public final class FakeAgentProfiles implements AgentProfileRepository {

    private final Map<String, AgentProfile> agents = new LinkedHashMap<>();

    @Override
    public void save(AgentProfile agent) {
        agents.put(agent.id(), agent);
    }

    @Override
    public Optional<AgentProfile> findById(String agentId) {
        return Optional.ofNullable(agents.get(agentId));
    }

    @Override
    public boolean existsByAlias(String alias) {
        return agents.values().stream().anyMatch(agent -> agent.alias().equalsIgnoreCase(alias));
    }

    @Override
    public List<AgentProfile> findAllById(Collection<String> agentIds) {
        return agents.values().stream().filter(agent -> agentIds.contains(agent.id())).toList();
    }
}