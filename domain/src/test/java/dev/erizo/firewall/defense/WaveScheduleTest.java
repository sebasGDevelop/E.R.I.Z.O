package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WaveScheduleTest {

    private static final MapLayout MAP = straightMap();
    private static final EnemyPath PATH = straightPath();

    private static MapLayout straightMap() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            List<TileType> row = new ArrayList<>();
            for (int x = 0; x < MapLayout.WIDTH; x++) {
                row.add(y == 0 ? TileType.PATH : TileType.BLOCKED);
            }
            rows.add(row);
        }
        rows.get(0).set(0, TileType.SPAWN);
        rows.get(0).set(MapLayout.WIDTH - 1, TileType.NODE);
        return MapLayout.fromRows(rows);
    }

    private static EnemyPath straightPath() {
        List<GridPosition> steps = new ArrayList<>();
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            steps.add(new GridPosition(x, 0));
        }
        return EnemyPath.over(MAP, steps);
    }

    private static List<WaveDefinition> oneWormyWave() {
        return List.of(new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
    }

    private static WaveSchedule schedule() {
        return new WaveSchedule(oneWormyWave(), new WaveBuilder());
    }

    @Test
    void buildTicksRemaining_atTheStart_isTheFullBuildTime() {
        assertThat(schedule().buildTicksRemaining(0)).isEqualTo(Wave.BUILD_TIME_TICKS);
    }

    @Test
    void spawnDue_duringBuildTimeBeforeWaveOne_spawnsNothing() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = schedule();

        schedule.spawnDue(match, new EnemyFactory(), Wave.BUILD_TIME_TICKS - 1);

        assertThat(match.enemies()).isEmpty();
    }

    @Test
    void spawnDue_onceBuildTimeBeforeWaveOneHasPassed_spawnsTheWave() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = schedule();

        schedule.spawnDue(match, new EnemyFactory(), Wave.BUILD_TIME_TICKS);

        assertThat(match.enemies()).hasSize(1);
    }

    private static List<WaveDefinition> twoWaves() {
        return List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
    }

    private static WaveSchedule twoWaveSchedule() {
        return new WaveSchedule(twoWaves(), new WaveBuilder());
    }

    @Test
    void callNext_waveOneDuringItsBuildTime_paysNoBonus() {
        WaveSchedule schedule = twoWaveSchedule();

        int bonus = schedule.callNext(0);

        assertThat(bonus).isZero();
    }

    @Test
    void canCallNext_beforeWaveOneHasSpawned_isTrue() {
        assertThat(twoWaveSchedule().canCallNext(0)).isTrue();
    }

    @Test
    void callBonus_duringBuildTimeBeforeWaveTwo_paysForTheWholeSecondsSaved() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = twoWaveSchedule();
        EnemyFactory factory = new EnemyFactory();
        int tick = 0;
        while (schedule.currentWaveNumber() != 2 && tick <= 5_000) {
            schedule.spawnDue(match, factory, tick);
            match.advanceEnemies();
            schedule.advance(match, tick);
            tick++;
        }

        int remaining = schedule.buildTicksRemaining(tick);

        assertThat(schedule.callBonus(tick)).isEqualTo(Math.floorDiv(remaining, 10) * 2);
    }

    @Test
    void callBonus_whileEnemiesLinger_isSixty() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = twoWaveSchedule();
        EnemyFactory factory = new EnemyFactory();

        schedule.spawnDue(match, factory, Wave.BUILD_TIME_TICKS);

        assertThat(schedule.callBonus(Wave.BUILD_TIME_TICKS)).isEqualTo(60);
    }

    @Test
    void canCallNext_whileEnemiesLinger_isTrue() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = twoWaveSchedule();
        EnemyFactory factory = new EnemyFactory();

        schedule.spawnDue(match, factory, Wave.BUILD_TIME_TICKS);

        assertThat(schedule.canCallNext(Wave.BUILD_TIME_TICKS)).isTrue();
    }

    @Test
    void canCallNext_afterTheLastWaveHasSpawned_isFalse() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = schedule();
        EnemyFactory factory = new EnemyFactory();

        schedule.spawnDue(match, factory, Wave.BUILD_TIME_TICKS);

        assertThat(schedule.canCallNext(Wave.BUILD_TIME_TICKS)).isFalse();
    }

    @Test
    void callNext_whenNoWaveCanBeCalled_isRejected() {
        DefenseMatch match = DefenseMatch.start(MAP, PATH);
        WaveSchedule schedule = schedule();
        EnemyFactory factory = new EnemyFactory();
        schedule.spawnDue(match, factory, Wave.BUILD_TIME_TICKS);

        assertThatThrownBy(() -> schedule.callNext(Wave.BUILD_TIME_TICKS))
                .isInstanceOf(WaveCallNotAllowedException.class);
    }
}
