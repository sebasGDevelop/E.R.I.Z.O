package dev.erizo.firewall.application;

import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.AliasTakenException;
import java.time.Clock;

/** Registers a hedgehog agent under a unique public alias. */
public final class RegisterAgentUseCase {

    private final AgentProfileRepository agents;
    private final IdGenerator ids;
    private final Clock clock;

    public RegisterAgentUseCase(AgentProfileRepository agents, IdGenerator ids, Clock clock) {
        this.agents = agents;
        this.ids = ids;
        this.clock = clock;
    }

    /** Creates the agent, rejecting an invalid alias or group and an alias already in use. */
    public AgentProfile register(String alias, String group) {
        AgentProfile agent = new AgentProfile(ids.next(), alias, group, clock.instant());
        if (agents.existsByAlias(agent.alias())) {
            throw new AliasTakenException("Alias already taken: " + agent.alias());
        }
        agents.save(agent);
        return agent;
    }
}
