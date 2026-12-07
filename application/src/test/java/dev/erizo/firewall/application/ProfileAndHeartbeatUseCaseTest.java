package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.shared.Seed;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ProfileAndHeartbeatUseCaseTest {

    private final CommunityTestKit kit = new CommunityTestKit();
    private final String agentId = kit.registerAgent.register("Agent Truffle", null).id();

    private void heartbeatAfter(Duration gap) {
        kit.clock.advance(gap);
        kit.heartbeats.record(agentId);
    }

    @Test
    void profile_newAgent_isEmpty() {
        assertThat(kit.profiles.profile(agentId).matches()).isZero();
    }

    @Test
    void profile_unknownAgent_isRejected() {
        assertThatThrownBy(() -> kit.profiles.profile("nobody"))
                .isInstanceOf(UnknownAgentException.class)
                .hasMessage("Unknown agent: nobody");
    }

    @Test
    void profile_addsUpTheAgentsMatches() {
        MatchSubmission win = new MatchSubmission(agentId, FakeContent.EASY_MAP, new Seed(7), MatchMode.STANDARD,
                8, 12, 5400, List.of());
        kit.submitMatch.submit(win, Optional.empty());

        assertThat(kit.profiles.profile(agentId).wins()).isEqualTo(1);
    }

    @Test
    void record_heartbeatsAMinuteApart_countActivePlaytime() {
        kit.heartbeats.record(agentId);
        heartbeatAfter(Duration.ofMinutes(1));
        heartbeatAfter(Duration.ofMinutes(1));

        assertThat(kit.profiles.profile(agentId).activeMinutes()).isEqualTo(2);
    }

    @Test
    void record_heartbeatsThreeMinutesApart_doNotCount() {
        kit.heartbeats.record(agentId);
        heartbeatAfter(Duration.ofMinutes(3));

        assertThat(kit.profiles.profile(agentId).activeMinutes()).isZero();
    }

    @Test
    void record_unknownAgent_isRejected() {
        assertThatThrownBy(() -> kit.heartbeats.record("nobody")).isInstanceOf(UnknownAgentException.class);
    }

    @Test
    void record_anHourOfPlay_unlocksHourInTheField() {
        kit.heartbeats.record(agentId);
        for (int minute = 0; minute < 60; minute++) {
            heartbeatAfter(Duration.ofMinutes(1));
        }

        assertThat(kit.unlocked.findByAgent(agentId)).extracting(unlocked -> unlocked.achievement().id())
                .contains("hour-in-the-field");
    }
}
