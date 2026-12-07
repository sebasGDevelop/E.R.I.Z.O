package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class AgentProfileTest {

    private static final Instant JOINED = Instant.parse("2026-12-07T15:00:00Z");

    @Test
    void new_validAliasAndGroup_isAccepted() {
        AgentProfile agent = new AgentProfile("agent-1", "Agent Truffle", "potato-patch", JOINED);

        assertThat(agent.alias()).isEqualTo("Agent Truffle");
    }

    @Test
    void new_aliasTooShort_isRejected() {
        assertThatThrownBy(() -> new AgentProfile("agent-1", "Yo", null, JOINED)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_aliasWithSymbols_isRejected() {
        assertThatThrownBy(() -> new AgentProfile("agent-1", "<script>", null, JOINED))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_groupWithCapitals_isRejected() {
        assertThatThrownBy(() -> new AgentProfile("agent-1", "Agent Yam", "Potato Patch", JOINED))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_blankGroup_meansNoGroup() {
        assertThat(new AgentProfile("agent-1", "Agent Yam", " ", JOINED).group()).isNull();
    }

    @Test
    void aliasKey_ignoresCase() {
        assertThat(new AgentProfile("agent-1", "Agent Yam", null, JOINED).aliasKey()).isEqualTo("agent yam");
    }
}
