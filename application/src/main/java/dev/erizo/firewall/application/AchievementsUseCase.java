package dev.erizo.firewall.application;

import dev.erizo.firewall.community.Achievement;
import dev.erizo.firewall.community.Profile;
import dev.erizo.firewall.community.UnlockedAchievement;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Lists the achievements and unlocks the ones an agent has newly earned. */
public final class AchievementsUseCase {

    private final GetProfileUseCase profiles;
    private final UnlockedAchievementRepository unlocked;
    private final Clock clock;

    public AchievementsUseCase(GetProfileUseCase profiles, UnlockedAchievementRepository unlocked, Clock clock) {
        this.profiles = profiles;
        this.unlocked = unlocked;
        this.clock = clock;
    }

    /** One page of every achievement an agent can unlock. */
    public Page<Achievement> catalog(PageQuery query) {
        return Page.of(Arrays.asList(Achievement.values()), query);
    }

    /** One page of the achievements the agent has unlocked, oldest first. */
    public Page<UnlockedAchievement> unlockedBy(String agentId, PageQuery query) {
        String id = profiles.agent(agentId).id();
        return Page.of(unlocked.findByAgent(id), query);
    }

    /** Unlocks every achievement the agent's profile now meets and had not unlocked, returning those. */
    public List<UnlockedAchievement> unlockEarned(String agentId) {
        Profile profile = profiles.profile(agentId);
        Set<Achievement> already = unlocked.findByAgent(agentId).stream()
                .map(UnlockedAchievement::achievement)
                .collect(Collectors.toSet());
        List<UnlockedAchievement> earned = Arrays.stream(Achievement.values())
                .filter(achievement -> !already.contains(achievement))
                .filter(achievement -> achievement.isEarnedBy(profile))
                .map(achievement -> new UnlockedAchievement(agentId, achievement, clock.instant()))
                .toList();
        earned.forEach(unlocked::save);
        return earned;
    }
}
