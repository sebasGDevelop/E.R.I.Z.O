package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.AliasTakenException;
import org.junit.jupiter.api.Test;

class RegisterAgentUseCaseTest {

    private final CommunityTestKit kit = new CommunityTestKit();

    @Test
    void register_storesTheAgent() {
        AgentProfile agent = kit.registerAgent.register("Agent Truffle", "potato-patch");

        assertThat(kit.agents.findById(agent.id())).contains(agent);
    }

    @Test
    void register_stampsTheCurrentTime() {
        AgentProfile agent = kit.registerAgent.register("Agent Truffle", null);

        assertThat(agent.createdAt()).isEqualTo(CommunityTestKit.NOW);
    }

    @Test
    void register_aliasTakenInAnotherCase_isRejected() {
        kit.registerAgent.register("Agent Truffle", null);

        assertThatThrownBy(() -> kit.registerAgent.register("agent truffle", null))
                .isInstanceOf(AliasTakenException.class)
                .hasMessage("Alias already taken: agent truffle");
    }

    @Test
    void register_invalidAlias_isRejected() {
        assertThatThrownBy(() -> kit.registerAgent.register("", null)).isInstanceOf(IllegalArgumentException.class);
    }
}
