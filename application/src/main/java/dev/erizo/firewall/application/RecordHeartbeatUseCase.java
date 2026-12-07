package dev.erizo.firewall.application;

import dev.erizo.firewall.community.PlaytimeTracker;
import java.time.Clock;

/** Records that an agent is playing, adding to their active playtime and unlocking what it earns. */
public final class RecordHeartbeatUseCase {

    private final GetProfileUseCase profiles;
    private final PlaytimeRepository playtimes;
    private final AchievementsUseCase achievements;
    private final Clock clock;

    public RecordHeartbeatUseCase(
            GetProfileUseCase profiles, PlaytimeRepository playtimes, AchievementsUseCase achievements, Clock clock) {
        this.profiles = profiles;
        this.playtimes = playtimes;
        this.achievements = achievements;
        this.clock = clock;
    }

    /** Records a heartbeat from the agent now, rejecting an unknown agent. */
    public void record(String agentId) {
        String id = profiles.agent(agentId).id();
        PlaytimeTracker tracker = playtimes.findByAgent(id).orElse(PlaytimeTracker.start(id));
        playtimes.save(tracker.heartbeatAt(clock.instant()));
        achievements.unlockEarned(id);
    }
}
