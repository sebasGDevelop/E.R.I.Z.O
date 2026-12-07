package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class PlaytimeTrackerTest {

    private static final Instant START = Instant.parse("2026-12-07T15:00:00Z");

    @Test
    void heartbeatAt_firstHeartbeat_countsNoTime() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1").heartbeatAt(START);

        assertThat(tracker.activeSeconds()).isZero();
    }

    @Test
    void heartbeatAt_oneMinuteLater_countsTheMinute() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1").heartbeatAt(START).heartbeatAt(START.plusSeconds(60));

        assertThat(tracker.activeMinutes()).isEqualTo(1);
    }

    @Test
    void heartbeatAt_exactlyTwoMinutesLater_countsTheGap() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1").heartbeatAt(START).heartbeatAt(START.plusSeconds(120));

        assertThat(tracker.activeSeconds()).isEqualTo(120);
    }

    @Test
    void heartbeatAt_moreThanTwoMinutesLater_doesNotCountTheGap() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1").heartbeatAt(START).heartbeatAt(START.plusSeconds(121));

        assertThat(tracker.activeSeconds()).isZero();
    }

    @Test
    void heartbeatAt_afterABreak_countsFromTheNewHeartbeat() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1")
                .heartbeatAt(START)
                .heartbeatAt(START.plusSeconds(600))
                .heartbeatAt(START.plusSeconds(660));

        assertThat(tracker.activeSeconds()).isEqualTo(60);
    }

    @Test
    void heartbeatAt_earlierThanTheLastOne_changesNothing() {
        PlaytimeTracker tracker = PlaytimeTracker.start("agent-1").heartbeatAt(START);

        assertThat(tracker.heartbeatAt(START.minusSeconds(30))).isEqualTo(tracker);
    }

    @Test
    void activeMinutes_roundsDownToWholeMinutes() {
        PlaytimeTracker tracker = new PlaytimeTracker("agent-1", 179, START);

        assertThat(tracker.activeMinutes()).isEqualTo(2);
    }
}
