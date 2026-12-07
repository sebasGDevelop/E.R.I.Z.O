package dev.erizo.firewall.application;

import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.PlaytimeTracker;
import dev.erizo.firewall.community.Profile;
import dev.erizo.firewall.community.UnknownAgentException;
import java.time.Clock;
import java.time.LocalDate;

/** Reads an agent and adds up their profile from their matches and playtime. */
public final class GetProfileUseCase {

    private final AgentProfileRepository agents;
    private final MatchRecordRepository matches;
    private final PlaytimeRepository playtimes;
    private final Clock clock;

    public GetProfileUseCase(
            AgentProfileRepository agents, MatchRecordRepository matches, PlaytimeRepository playtimes, Clock clock) {
        this.agents = agents;
        this.matches = matches;
        this.playtimes = playtimes;
        this.clock = clock;
    }

    /** The agent with the given id, rejecting an unknown id. */
    public AgentProfile agent(String agentId) {
        return agents.findById(agentId).orElseThrow(() -> new UnknownAgentException("Unknown agent: " + agentId));
    }

    /** The agent's profile as of today. */
    public Profile profile(String agentId) {
        AgentProfile agent = agent(agentId);
        PlaytimeTracker playtime = playtimes.findByAgent(agent.id()).orElse(PlaytimeTracker.start(agent.id()));
        return Profile.of(matches.findByAgent(agent.id()), playtime, LocalDate.now(clock));
    }
}
