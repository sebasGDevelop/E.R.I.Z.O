package dev.erizo.firewall.community;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Predicate;

/** The achievements an agent can unlock, each with the condition its profile has to meet. */
public enum Achievement {
    FIRST_SPROUT("first-sprout", "First Sprout", "Finish your first match",
            profile -> profile.matches() >= 1),
    FULL_HARVEST("full-harvest", "Full Harvest", "Win a match with the Central Node still standing",
            profile -> profile.wins() >= 1),
    DAILY_GARDENER("daily-gardener", "Daily Gardener", "Play a daily challenge",
            profile -> profile.dailyStreak() >= 1),
    THREE_DAY_STREAK("three-day-streak", "Three-Day Streak", "Play the daily challenge three days in a row",
            profile -> profile.dailyStreak() >= 3),
    GREEN_THUMB("green-thumb", "Green Thumb", "Score 5000 points in a single match",
            profile -> profile.bestScore() >= 5000),
    HOUR_IN_THE_FIELD("hour-in-the-field", "Hour in the Field", "Play for 60 minutes of active playtime",
            profile -> profile.activeMinutes() >= 60);

    private final String id;
    private final String title;
    private final String condition;
    private final Predicate<Profile> earned;

    Achievement(String id, String title, String condition, Predicate<Profile> earned) {
        this.id = id;
        this.title = title;
        this.condition = condition;
        this.earned = earned;
    }

    /** The achievement with the given id, if there is one. */
    public static Optional<Achievement> fromId(String id) {
        return Arrays.stream(values()).filter(achievement -> achievement.id.equals(id)).findFirst();
    }

    /** Whether the given profile meets this achievement's condition. */
    public boolean isEarnedBy(Profile profile) {
        return earned.test(profile);
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String condition() {
        return condition;
    }
}
