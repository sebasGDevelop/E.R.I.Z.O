package dev.erizo.firewall.missions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.MatchReplay;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.MatchTicker;
import dev.erizo.firewall.defense.MissionAlreadyAnsweredException;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.ReleaseOneMap;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnswerMissionCommandTest {

    private static final Seed SEED = new Seed(11);
    private static final int CORRECT_OPTION = 0;
    private static final int WRONG_OPTION = 1;
    private static final int ANSWER_TICK = 250;
    private static final int MISSION_POINTS = 300;
    private static final int TICK_LIMIT = 20_000;

    private final Mission intercept = new InterceptMessageMission("intercept-the-message");

    private static List<WaveDefinition> twoSmallWaves() {
        return List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 2, 20, 0))),
                new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 2, 20, 0))));
    }

    private static CommandLog defendOnly() {
        CommandLog log = new CommandLog();
        log.record(new PlaceTowerCommand(0, TowerKind.SPIKE_WALL, new GridPosition(3, 2)));
        return log;
    }

    private CommandLog defendAndAnswer(int option) {
        CommandLog log = defendOnly();
        log.record(new AnswerMissionCommand(ANSWER_TICK, intercept, option));
        return log;
    }

    private static MatchResult replay(CommandLog log) {
        return new MatchReplay(ReleaseOneMap.layout(), ReleaseOneMap.path(), twoSmallWaves()).run(SEED, log);
    }

    private static MatchResult playLive(CommandLog recorded) {
        CommandLog live = new CommandLog();
        MatchTicker ticker = new MatchTicker(
                ReleaseOneMap.layout(), ReleaseOneMap.path(), twoSmallWaves(), live, new DomainEventPublisher());
        while (!ticker.isOver() && ticker.tick() < TICK_LIMIT) {
            recorded.commandsAt(ticker.tick()).forEach(live::record);
            ticker.advance();
        }
        return ticker.result();
    }

    @Test
    void replay_correctAnswer_addsMissionBitsAndPointsToTheScore() {
        long withoutMission = replay(defendOnly()).score();

        long withCorrectAnswer = replay(defendAndAnswer(CORRECT_OPTION)).score();

        assertThat(withCorrectAnswer - withoutMission).isEqualTo(MissionResult.COMPLETION_BITS + MISSION_POINTS);
    }

    @Test
    void replay_wrongAnswer_leavesTheScoreUnchanged() {
        long withoutMission = replay(defendOnly()).score();

        long withWrongAnswer = replay(defendAndAnswer(WRONG_OPTION)).score();

        assertThat(withWrongAnswer).isEqualTo(withoutMission);
    }

    @Test
    void playedLive_answerReachesTheSameResultAsItsReplay() {
        MatchResult replayed = replay(defendAndAnswer(CORRECT_OPTION));

        MatchResult live = playLive(defendAndAnswer(CORRECT_OPTION));

        assertThat(live).isEqualTo(replayed);
    }

    @Test
    void replay_answeringTheSameMissionTwice_isRejected() {
        CommandLog log = defendAndAnswer(CORRECT_OPTION);
        log.record(new AnswerMissionCommand(ANSWER_TICK + 1, intercept, CORRECT_OPTION));

        assertThatThrownBy(() -> replay(log)).isInstanceOf(MissionAlreadyAnsweredException.class);
    }
}
