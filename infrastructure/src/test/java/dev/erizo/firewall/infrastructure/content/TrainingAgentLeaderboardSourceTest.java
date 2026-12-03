package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.NodeIntegrity;
import dev.erizo.firewall.defense.Wave;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TrainingAgentLeaderboardSourceTest {

    private static final JsonContentSource CONTENT = new JsonContentSource();
    private static final int MAX_CALL_BONUS_PER_WAVE = Wave.BUILD_TIME_TICKS / 10 * 2;

    private final TrainingAgentLeaderboardSource source = new TrainingAgentLeaderboardSource("treehouse-grove");

    private static int bountyOf(WaveDefinition wave) {
        return wave.groups().stream()
                .mapToInt(group -> group.count() * EnemyKind.fromContentId(group.enemyType()).stats().bitsReward())
                .sum();
    }

    private static int bitsAvailableBy(TrainingAgentFileDto row, List<WaveDefinition> waves, int startingBits) {
        int wavesFought = Math.min(row.wavesCleared() + 1, waves.size());
        int bounty = waves.subList(0, wavesFought).stream()
                .mapToInt(TrainingAgentLeaderboardSourceTest::bountyOf).sum();
        int callBonus = row.wavesCleared() * MAX_CALL_BONUS_PER_WAVE;
        return startingBits + bounty + callBonus;
    }

    private static boolean isReachable(TrainingAgentFileDto row, List<WaveDefinition> waves, int startingBits) {
        boolean wonEveryWave = row.wavesCleared() == waves.size();
        boolean integrityFits = wonEveryWave
                ? row.nodeIntegrity() >= 1 && row.nodeIntegrity() <= NodeIntegrity.STARTING_VALUE
                : row.nodeIntegrity() == 0;
        return row.wavesCleared() >= 0
                && row.wavesCleared() <= waves.size()
                && integrityFits
                && row.bitsLeft() >= 0
                && row.bitsLeft() <= bitsAvailableBy(row, waves, startingBits)
                && row.towersSold() >= 0;
    }

    @Test
    void weekly_listsEveryTrainingAgentOfTheLevel() {
        assertThat(source.weekly().ranked()).hasSize(11);
    }

    @Test
    void weekly_marksEveryEntryAsATrainingAgent() {
        assertThat(source.weekly().ranked()).allMatch(ranked -> ranked.entry().trainingAgent());
    }

    @Test
    void weekly_scoresAWinWithTheScoreFormula() {
        long spinelock = source.weekly().ranked().stream()
                .map(ranked -> ranked.entry())
                .filter(entry -> entry.agentName().equals("Agent Spinelock"))
                .findFirst().orElseThrow().score();

        assertThat(spinelock).isEqualTo(8 * 500 + 18 * 100 + 142 - 10);
    }

    @Test
    void weekly_putsTheStrongestAgentFirst() {
        assertThat(source.weekly().top(1).get(0).entry().agentName()).isEqualTo("Agent Spinelock");
    }

    @ParameterizedTest
    @ValueSource(strings = {"treehouse-grove", "root-cellar", "canopy-uplink"})
    void weekly_eachLevelHasNoTiedScores(String mapId) {
        List<Long> scores = new TrainingAgentLeaderboardSource(mapId).weekly().ranked().stream()
                .map(ranked -> ranked.entry().score()).toList();

        assertThat(scores).doesNotHaveDuplicates();
    }

    @ParameterizedTest
    @ValueSource(strings = {"treehouse-grove", "root-cellar", "canopy-uplink"})
    void seed_everyTrainingAgentPlayedAMatchTheLevelCanProduce(String mapId) {
        MapDefinition map = CONTENT.map(mapId);
        List<WaveDefinition> waves = CONTENT.loadWaves(mapId);

        assertThat(new TrainingAgentLeaderboardSource(mapId).readRows())
                .allMatch(row -> isReachable(row, waves, map.startingBits()));
    }

    @Test
    void weekly_withMissingLevelFile_failsWithContentError() {
        TrainingAgentLeaderboardSource missing = new TrainingAgentLeaderboardSource("no-such-level");

        assertThatThrownBy(missing::weekly).isInstanceOf(ContentLoadException.class);
    }
}
