package dev.erizo.firewall.validator;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayServiceTest {

    private static final String MAP = "treehouse-grove";
    private static final JsonContentSource CONTENT = new JsonContentSource();
    private static final String VERSION = WaveSetVersion.of(CONTENT.loadWaves(MAP));
    private static final List<RecordedCommand> DEFENSE = List.of(
            RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL, new GridPosition(2, 0)),
            RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL, new GridPosition(3, 2)));

    private final ReplayService replays = new ReplayService(CONTENT, CONTENT);

    private static ValidationRequest match(List<RecordedCommand> commands, long clientScore) {
        return new ValidationRequest(MAP, 0, "standard", VERSION, 1.0, clientScore, commands);
    }

    private long replayedScore(List<RecordedCommand> commands) {
        return replays.validate(match(commands, 0)).serverScore();
    }

    @Test
    void validate_claimedScoreMatchesTheReplay_isConfirmed() {
        long score = replayedScore(DEFENSE);

        assertThat(replays.validate(match(DEFENSE, score)).valid()).isTrue();
    }

    @Test
    void validate_tamperedScore_isRejectedWithTheReplayedScore() {
        long score = replayedScore(DEFENSE);

        assertThat(replays.validate(match(DEFENSE, score + 1)))
                .isEqualTo(ValidationResult.rejected(score, "The replay scored " + score + ", not the claimed "
                        + (score + 1)));
    }

    @Test
    void validate_towerOffABuildSpot_isRejected() {
        List<RecordedCommand> offSpot = List.of(RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL,
                new GridPosition(0, 0)));

        assertThat(replays.validate(match(offSpot, 0)).reason()).contains("not a build spot");
    }

    @Test
    void validate_waveCalledBeforeTheCurrentOneFullySpawned_isRejected() {
        List<RecordedCommand> earlyCalls = List.of(RecordedCommand.callWave(0), RecordedCommand.callWave(5));

        assertThat(replays.validate(match(earlyCalls, 0)).reason()).startsWith("Illegal command");
    }

    @Test
    void validate_anotherWaveSetVersion_isRejected() {
        ValidationRequest outdated = new ValidationRequest(MAP, 0, "standard", "an-old-version", 1.0, 0, List.of());

        assertThat(replays.validate(outdated).valid()).isFalse();
    }

    @Test
    void validate_unknownLevel_isRejected() {
        ValidationRequest unknown = new ValidationRequest("sunflower-field", 0, "standard", VERSION, 1.0, 0, List.of());

        assertThat(replays.validate(unknown).valid()).isFalse();
    }

    @Test
    void validate_commandFarInTheFuture_isRejectedWithoutReplaying() {
        List<RecordedCommand> endless = List.of(RecordedCommand.callWave(ReplayService.MAX_COMMAND_TICK + 1));

        assertThat(replays.validate(match(endless, 0)).reason()).contains("after tick");
    }

    @Test
    void validate_dailyMultiplier_scalesTheReplayedScore() {
        long score = replayedScore(DEFENSE);
        ValidationRequest daily = new ValidationRequest(MAP, 0, "daily", VERSION, 1.5, (long) Math.floor(score * 1.5),
                DEFENSE);

        assertThat(replays.validate(daily).valid()).isTrue();
    }
}
