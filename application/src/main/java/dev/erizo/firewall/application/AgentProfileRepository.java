package dev.erizo.firewall.application;

import dev.erizo.firewall.community.AgentProfile;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Stores the registered agents. */
public interface AgentProfileRepository {

    /** Stores a new agent, rejecting an alias another agent already uses. */
    void save(AgentProfile agent);

    /** The agent with the given id, if registered. */
    Optional<AgentProfile> findById(String agentId);

    /** Whether an agent already uses the alias, ignoring case. */
    boolean existsByAlias(String alias);

    /** The registered agents among the given ids. */
    List<AgentProfile> findAllById(Collection<String> agentIds);
}