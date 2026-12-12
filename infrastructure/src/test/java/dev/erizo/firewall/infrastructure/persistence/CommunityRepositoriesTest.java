package dev.erizo.firewall.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.Achievement;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.AliasTakenException;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.PlaytimeTracker;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.community.UnlockedAchievement;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@Import(PersistenceConfiguration.class)
@TestPropertySource(properties = "erizo.content.root=seed-content")
class CommunityRepositoriesTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final LocalDate TODAY = LocalDate.parse("2026-12-09");
    private static final GridPosition SPOT = new GridPosition(4, 2);

    @Autowired
    private JpaAgentProfileRepository agents;

    @Autowired
    private JpaMatchRecordRepository matches;

    @Autowired
    private JpaPlaytimeRepository playtimes;

    @Autowired
    private JpaUnlockedAchievementRepository unlocked;

    private static MatchRecord match(String id, MatchMode mode, List<RecordedCommand> commands) {
        return new MatchRecord(id, "agent-1", "seed-grove", new Seed(42), mode, TODAY, 2, 15, 2540,
                MatchStatus.PENDING_VALIDATION, commands);
    }

    @Test
    void agents_storedAgent_isFoundById() {
        AgentProfile truffle = new AgentProfile("agent-1", "Agent Truffle", "potato-patch", NOW);
        agents.save(truffle);

        assertThat(agents.findById("agent-1")).contains(truffle);
    }

    @Test
    void agents_aliasExistsIgnoringCase() {
        agents.save(new AgentProfile("agent-1", "Agent Truffle", null, NOW));

        assertThat(agents.existsByAlias("AGENT TRUFFLE")).isTrue();
    }

    @Test
    void agents_sameAliasInAnotherCase_isRefusedByTheDatabase() {
        agents.save(new AgentProfile("agent-1", "Agent Truffle", null, NOW));

        assertThatThrownBy(() -> agents.save(new AgentProfile("agent-2", "agent truffle", null, NOW)))
                .isInstanceOf(AliasTakenException.class);
    }

    @Test
    void matches_keepEveryCommandAndDetail() {
        List<RecordedCommand> commands = List.of(
                RecordedCommand.placeTower(5, TowerKind.HONEYPOT, SPOT),
                RecordedCommand.callWave(40),
                RecordedCommand.upgradeTower(90, SPOT, UpgradeKind.DOUBLE_SHOT),
                RecordedCommand.changeTarget(120, SPOT, TargetStrategyKind.CLOSEST),
                RecordedCommand.sellTower(300, SPOT));
        MatchRecord stored = match("match-1", MatchMode.STANDARD, commands);
        matches.save(stored, Optional.empty());

        assertThat(matches.findById("match-1")).contains(stored);
    }

    @Test
    void matches_foundByIdempotencyKeyOfTheSameAgent() {
        matches.save(match("match-1", MatchMode.STANDARD, List.of()), Optional.of("retry-1"));

        assertThat(matches.findByIdempotencyKey("agent-1", "retry-1")).map(MatchRecord::id).contains("match-1");
    }

    @Test
    void matches_idempotencyKeyOfAnotherAgent_isNotShared() {
        matches.save(match("match-1", MatchMode.STANDARD, List.of()), Optional.of("retry-1"));

        assertThat(matches.findByIdempotencyKey("agent-2", "retry-1")).isEmpty();
    }

    @Test
    void matches_secondDailyMatchOfTheDay_isRefusedByTheDatabase() {
        matches.save(match("match-1", MatchMode.DAILY, List.of()), Optional.empty());

        assertThatThrownBy(() -> matches.save(match("match-2", MatchMode.DAILY, List.of()), Optional.empty()))
                .isInstanceOf(DuplicateDailyMatchException.class);
    }

    @Test
    void matches_severalStandardMatchesOfTheDay_areAllKept() {
        matches.save(match("match-1", MatchMode.STANDARD, List.of()), Optional.empty());
        matches.save(match("match-2", MatchMode.STANDARD, List.of()), Optional.empty());

        assertThat(matches.findByAgent("agent-1")).hasSize(2);
    }

    @Test
    void matches_dailyMatchIsFoundForItsDay() {
        matches.save(match("match-1", MatchMode.DAILY, List.of()), Optional.empty());

        assertThat(matches.existsDaily("agent-1", TODAY)).isTrue();
    }

    @Test
    void matches_foundByMap() {
        matches.save(match("match-1", MatchMode.STANDARD, List.of()), Optional.empty());

        assertThat(matches.findByMap("seed-grove")).hasSize(1);
    }

    @Test
    void matches_deletedMatch_isGone() {
        matches.save(match("match-1", MatchMode.STANDARD, List.of()), Optional.empty());

        matches.delete("match-1");

        assertThat(matches.findById("match-1")).isEmpty();
    }

    @Test
    void playtimes_savedTwice_keepsTheLatest() {
        playtimes.save(new PlaytimeTracker("agent-1", 60, NOW));
        playtimes.save(new PlaytimeTracker("agent-1", 120, NOW.plusSeconds(60)));

        assertThat(playtimes.findByAgent("agent-1")).map(PlaytimeTracker::activeSeconds).contains(120L);
    }

    @Test
    void unlocked_listedOldestFirst() {
        unlocked.save(new UnlockedAchievement("agent-1", Achievement.FULL_HARVEST, NOW.plusSeconds(5)));
        unlocked.save(new UnlockedAchievement("agent-1", Achievement.FIRST_SPROUT, NOW));

        assertThat(unlocked.findByAgent("agent-1")).extracting(UnlockedAchievement::achievement)
                .containsExactly(Achievement.FIRST_SPROUT, Achievement.FULL_HARVEST);
    }
}
