package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class OverlappingWavesTest {

    private static final MapLayout MAP = straightMap();
    private static final EnemyPath PATH = straightPath();

    private final List<Integer> clearedWaves = new ArrayList<>();
    private final DefenseMatch match = startedMatch();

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

    private DefenseMatch startedMatch() {
        DomainEventPublisher events = new DomainEventPublisher();
        events.register(new DomainEventListener() {
            @Override
            public void onWaveCleared(WaveCleared event) {
                clearedWaves.add(event.waveNumber());
            }
        });
        return DefenseMatch.start(MAP, PATH, events);
    }

    private static Enemy disinfected(Enemy enemy) {
        enemy.takeDamage(enemy.health());
        return enemy;
    }

    @Test
    void hasActiveEnemiesOfWave_tellsTheWavesApart() {
        match.addEnemy(Enemy.spawn(new EnemyId(1), EnemyKind.WORMY, 1));
        match.addEnemy(Enemy.spawn(new EnemyId(2), EnemyKind.WORMY, 2));

        assertThat(match.hasActiveEnemiesOfWave(1)).isTrue();
    }

    @Test
    void advanceEnemies_resolvingWaveOneWhileWaveTwoRuns_clearsOnlyWaveOne() {
        Enemy waveOne = disinfected(Enemy.spawn(new EnemyId(1), EnemyKind.WORMY, 1));
        Enemy waveTwo = Enemy.spawn(new EnemyId(2), EnemyKind.WORMY, 2);
        match.addEnemy(waveOne);
        match.addEnemy(waveTwo);

        match.advanceEnemies();

        assertThat(match.hasActiveEnemiesOfWave(1)).isFalse();
    }

    @Test
    void advanceEnemies_resolvingWaveOneWhileWaveTwoRuns_leavesWaveTwoActive() {
        Enemy waveOne = disinfected(Enemy.spawn(new EnemyId(1), EnemyKind.WORMY, 1));
        Enemy waveTwo = Enemy.spawn(new EnemyId(2), EnemyKind.WORMY, 2);
        match.addEnemy(waveOne);
        match.addEnemy(waveTwo);

        match.advanceEnemies();

        assertThat(match.hasActiveEnemiesOfWave(2)).isTrue();
    }

    @Test
    void advance_overTwoWaves_clearsEachWaveOnceInOrder() {
        WaveSchedule schedule = new WaveSchedule(
                List.of(
                        new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                        new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 1, 0, 0)))),
                new WaveBuilder());
        EnemyFactory factory = new EnemyFactory();

        for (int tick = 0; tick < Wave.BUILD_TIME_TICKS * 3 + 200 && !schedule.allWavesCleared(); tick++) {
            schedule.spawnDue(match, factory, tick);
            match.advanceEnemies();
            schedule.advance(match, tick);
        }

        assertThat(clearedWaves).containsExactly(1, 2);
    }
}
