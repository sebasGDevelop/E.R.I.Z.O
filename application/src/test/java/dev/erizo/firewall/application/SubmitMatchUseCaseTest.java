package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import dev.erizo.firewall.community.DailyChallenge;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchRejectedException;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SubmitMatchUseCaseTest {

    private static final LocalDate TODAY = LocalDate.ofInstant(CommunityTestKit.NOW, ZoneOffset.UTC);

    private final CommunityTestKit kit = new CommunityTestKit();
    private final String agentId = kit.registerAgent.register("Agent Truffle", null).id();

    private MatchSubmission standard(String mapId, int wavesCleared) {
        return new MatchSubmission(agentId, mapId, new Seed(42), MatchMode.STANDARD, wavesCleared, 15, 5300,
                List.of(RecordedCommand.placeTower(5, TowerKind.SPIKE_WALL, new GridPosition(3, 1))));
    }

    private MatchSubmission daily(Seed seed) {
        DailyChallenge challenge = kit.dailyChallenges.today();
        return new MatchSubmission(agentId, challenge.mapId(), seed, MatchMode.DAILY, 8, 10, 6100, List.of());
    }

    @Test
    void submit_storesTheMatchAsPendingValidation() {
        MatchRecord match = kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty());

        assertThat(kit.matches.findById(match.id())).map(MatchRecord::status).contains(MatchStatus.PENDING_VALIDATION);
    }

    @Test
    void submit_datesTheMatchToday() {
        assertThat(kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty()).date()).isEqualTo(TODAY);
    }

    @Test
    void submit_keepsTheCommands() {
        MatchRecord match = kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty());

        assertThat(match.commands()).hasSize(1);
    }

    @Test
    void submit_sameIdempotencyKeyTwice_storesOneMatch() {
        kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.of("retry-1"));
        kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.of("retry-1"));

        assertThat(kit.matches.findByAgent(agentId)).hasSize(1);
    }

    @Test
    void submit_sameIdempotencyKeyTwice_returnsTheFirstMatch() {
        MatchRecord first = kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.of("retry-1"));

        assertThat(kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.of("retry-1"))).isEqualTo(first);
    }

    @Test
    void submit_unknownAgent_isRejected() {
        MatchSubmission stranger = new MatchSubmission("nobody", FakeContent.EASY_MAP, new Seed(1), MatchMode.STANDARD,
                1, 0, 100, List.of());

        assertThatThrownBy(() -> kit.submitMatch.submit(stranger, Optional.empty()))
                .isInstanceOf(UnknownAgentException.class);
    }

    @Test
    void submit_unknownMap_isRejected() {
        assertThatThrownBy(() -> kit.submitMatch.submit(standard("sunflower-field", 8), Optional.empty()))
                .isInstanceOf(UnknownMapException.class);
    }

    @Test
    void submit_moreWavesClearedThanTheMapHolds_isRejected() {
        assertThatThrownBy(() -> kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 9), Optional.empty()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("has only 8 waves");
    }

    @Test
    void submit_dailyMatchOnTodaysChallenge_isStored() {
        MatchRecord match = kit.submitMatch.submit(daily(kit.dailyChallenges.today().seed()), Optional.empty());

        assertThat(match.mode()).isEqualTo(MatchMode.DAILY);
    }

    @Test
    void submit_dailyMatchWithAnotherSeed_isRejected() {
        Seed other = new Seed(kit.dailyChallenges.today().seed().value() + 1);

        assertThatThrownBy(() -> kit.submitMatch.submit(daily(other), Optional.empty()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("map and seed of the challenge");
    }

    @Test
    void submit_secondDailyMatchOfTheDay_isRejected() {
        Seed seed = kit.dailyChallenges.today().seed();
        kit.submitMatch.submit(daily(seed), Optional.empty());

        assertThatThrownBy(() -> kit.submitMatch.submit(daily(seed), Optional.empty()))
                .isInstanceOf(DuplicateDailyMatchException.class)
                .hasMessage("The agent already played the daily challenge of " + TODAY);
    }

    @Test
    void submit_firstMatch_unlocksFirstSprout() {
        kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty());

        assertThat(kit.unlocked.findByAgent(agentId)).extracting(unlocked -> unlocked.achievement().id())
                .contains("first-sprout");
    }

    @Test
    void submit_replayAgrees_storesTheMatchAsValidated() {
        kit.validator.answer(new MatchVerdict(true, 5300, null));

        MatchRecord match = kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty());

        assertThat(match.status()).isEqualTo(MatchStatus.VALIDATED);
    }

    @Test
    void submit_tamperedScore_isRejected() {
        kit.validator.answer(new MatchVerdict(false, 5100, "The replay scored 5100, not the claimed 5300"));

        assertThatThrownBy(() -> kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty()))
                .isInstanceOf(MatchRejectedException.class)
                .hasMessageContaining("5100");
    }

    @Test
    void submit_tamperedScore_keepsTheMatchAsRejected() {
        kit.validator.answer(new MatchVerdict(false, 5100, "The replay scored 5100, not the claimed 5300"));

        catchThrowable(() -> kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.of("key-1")));

        assertThat(kit.matches.findByIdempotencyKey(agentId, "key-1")).map(MatchRecord::status)
                .contains(MatchStatus.REJECTED);
    }

    @Test
    void submit_dailyMatch_sendsTheModifierMultiplierToTheValidator() {
        DailyChallenge challenge = kit.dailyChallenges.today();

        kit.submitMatch.submit(daily(challenge.seed()), Optional.empty());

        assertThat(kit.validator.lastScoreMultiplier()).isEqualTo(challenge.modifier().scoreMultiplier());
    }

    @Test
    void submit_sendsTheVersionOfTheLevelsWaves() {
        kit.submitMatch.submit(standard(FakeContent.EASY_MAP, 8), Optional.empty());

        assertThat(kit.validator.lastWaveSetVersion())
                .isEqualTo(WaveSetVersion.of(kit.content.loadWaves(FakeContent.EASY_MAP)));
    }
}