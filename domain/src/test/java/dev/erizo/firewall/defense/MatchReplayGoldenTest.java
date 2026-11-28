package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchReplayGoldenTest {

    private static final Seed SEED = new Seed(7);
    private static final MapLayout MAP = buildMap();
    private static final EnemyPath PATH = straightPath();

    private static MapLayout buildMap() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            rows.get(0).set(x, TileType.PATH);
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

    static List<WaveDefinition> twoMixedWaves() {
        return List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 3, 20, 0))),
                new WaveDefinition(2, List.of(
                        new WaveGroupDefinition("trojy", 2, 30, 0),
                        new WaveGroupDefinition("phisher", 1, 0, 15))));
    }

    static List<WaveDefinition> swarmWave() {
        return List.of(new WaveDefinition(1, List.of(
                new WaveGroupDefinition("buzz_cloud", 12, 3, 0),
                new WaveGroupDefinition("wormy", 2, 10, 20))));
    }

    static List<WaveDefinition> overwhelmingWave() {
        return List.of(new WaveDefinition(1, List.of(new WaveGroupDefinition("trojy", 12, 5, 0))));
    }

    static CommandLog buildUpgradeAndSell() {
        CommandLog log = new CommandLog();
        log.record(new PlaceTowerCommand(0, TowerKind.SPIKE_WALL, new GridPosition(2, 1)));
        log.record(new PlaceTowerCommand(0, TowerKind.SCANNER_LENS, new GridPosition(6, 1)));
        log.record(new SellTowerCommand(400, new GridPosition(6, 1)));
        log.record(new UpgradeTowerCommand(450, new GridPosition(2, 1), UpgradeKind.EXTENDED_RANGE));
        return log;
    }

    static CommandLog valveOnly() {
        CommandLog log = new CommandLog();
        log.record(new PlaceTowerCommand(0, TowerKind.TRAFFIC_VALVE, new GridPosition(3, 1)));
        return log;
    }

    static MapLayout map() {
        return MAP;
    }

    static EnemyPath path() {
        return PATH;
    }

    @Test
    void run_twoMixedWavesWithUpgradeAndSell_matchesRecordedResult() {
        MatchResult result = new MatchReplay(MAP, PATH, twoMixedWaves()).run(SEED, buildUpgradeAndSell());

        assertThat(result).isEqualTo(new MatchResult(2, 18, 47, 2837));
    }

    @Test
    void run_swarmAgainstTrafficValve_matchesRecordedResult() {
        MatchResult result = new MatchReplay(MAP, PATH, swarmWave()).run(SEED, valveOnly());

        assertThat(result).isEqualTo(new MatchResult(1, 18, 42, 2342));
    }

    @Test
    void run_overwhelmingWaveWithoutTowers_matchesRecordedResult() {
        MatchResult result = new MatchReplay(MAP, PATH, overwhelmingWave()).run(SEED, new CommandLog());

        assertThat(result).isEqualTo(new MatchResult(0, 0, 100, 100));
    }
}
