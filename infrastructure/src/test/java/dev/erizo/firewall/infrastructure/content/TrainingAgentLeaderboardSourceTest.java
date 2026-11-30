package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.Bits;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.NodeIntegrity;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionResult;
import dev.erizo.firewall.missions.MissionSchedule;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TrainingAgentLeaderboardSourceTest {

    private static final List<WaveDefinition> WAVES = new JsonContentSource("content/waves.json").loadWaves();
    private static final Mission ANY_MISSION = new UnusedMission();
    private static final MissionSchedule MISSIONS = MissionSchedule.forReleaseOne(ANY_MISSION, ANY_MISSION);

    private final TrainingAgentLeaderboardSource source = new TrainingAgentLeaderboardSource();

    private static int bountyOf(WaveDefinition wave) {
        return wave.groups().stream()
                .mapToInt(group -> group.count() * EnemyKind.fromContentId(group.enemyType()).stats().bitsReward())
                .sum();
    }

    private static int bitsAvailableBy(TrainingAgentFileDto row) {
        int wavesFought = Math.min(row.wavesCleared() + 1, WAVES.size());
        int bounty = WAVES.subList(0, wavesFought).stream().mapToInt(TrainingAgentLeaderboardSourceTest::bountyOf).sum();
        return Bits.STARTING_AMOUNT + row.missionsCompleted() * MissionResult.COMPLETION_BITS + bounty;
    }

    private static long missionsOfferedBy(int wavesCleared) {
        return IntStream.rangeClosed(1, wavesCleared)
                .filter(wave -> MISSIONS.offeredAfterWave(wave).isPresent())
                .count();
    }

    private static boolean isReachable(TrainingAgentFileDto row) {
        boolean wonEveryWave = row.wavesCleared() == WAVES.size();
        boolean integrityFits = wonEveryWave
                ? row.nodeIntegrity() >= 1 && row.nodeIntegrity() <= NodeIntegrity.STARTING_VALUE
                : row.nodeIntegrity() == 0;
        return row.wavesCleared() >= 0
                && row.wavesCleared() <= WAVES.size()
                && integrityFits
                && row.missionsCompleted() >= 0
                && row.missionsCompleted() <= missionsOfferedBy(row.wavesCleared())
                && row.bitsLeft() >= 0
                && row.bitsLeft() <= bitsAvailableBy(row)
                && row.towersSold() >= 0;
    }

    private LeaderboardEntry entryNamed(String name) {
        return source.weekly().ranked().stream()
                .map(RankedEntry::entry)
                .filter(entry -> entry.agentName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void weekly_listsEveryTrainingAgent() {
        assertThat(source.weekly().ranked()).hasSize(11);
    }

    @Test
    void weekly_marksEveryEntryAsATrainingAgent() {
        assertThat(source.weekly().ranked()).allMatch(ranked -> ranked.entry().trainingAgent());
    }

    @Test
    void weekly_scoresAWinWithTheScoreFormula() {
        assertThat(entryNamed("Agent Spinelock").score()).isEqualTo(8 * 500 + 18 * 100 + 142 + 2 * 300 - 10);
    }

    @Test
    void weekly_scoresALossWithTheScoreFormula() {
        assertThat(entryNamed("Agent Sudo").score()).isEqualTo(3 * 500 + 12 + 300 - 5 * 10);
    }

    @Test
    void weekly_putsTheStrongestAgentFirst() {
        assertThat(source.weekly().top(1).get(0).entry().agentName()).isEqualTo("Agent Spinelock");
    }

    @Test
    void weekly_hasNoTiedScores() {
        List<Long> scores = source.weekly().ranked().stream().map(ranked -> ranked.entry().score()).toList();

        assertThat(scores).doesNotHaveDuplicates();
    }

    @Test
    void seed_everyTrainingAgentPlayedAMatchTheGameCanProduce() {
        assertThat(source.readRows()).allMatch(TrainingAgentLeaderboardSourceTest::isReachable);
    }

    @Test
    void weekly_withMissingFile_failsWithContentError() {
        TrainingAgentLeaderboardSource missing = new TrainingAgentLeaderboardSource("content/missing.json");

        assertThatThrownBy(missing::weekly).isInstanceOf(ContentLoadException.class);
    }

    private static final class UnusedMission implements Mission {

        @Override
        public String id() {
            return "unused";
        }

        @Override
        public String prompt() {
            return "";
        }

        @Override
        public List<String> options() {
            return List.of();
        }

        @Override
        public MissionResult evaluate(int chosenOption) {
            return MissionResult.failed("unused", "");
        }
    }
}
