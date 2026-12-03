package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.MatchReplay;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.MatchTicker;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LevelBalanceTest {

    private static final Seed SEED = new Seed(1);
    private static final int TICK_LIMIT = 40_000;

    private final JsonContentSource content = new JsonContentSource();

    private MatchResult play(String mapId, CommandLog log) {
        MapDefinition map = content.map(mapId);
        MapTrace trace = MapTrace.of(map);
        List<WaveDefinition> waves = content.loadWaves(mapId);
        return new MatchReplay(trace.layout(), trace.path(), waves).run(SEED, log, map.startingBits());
    }

    private CommandLog defense(String mapId, TowerPlan... plan) {
        MapDefinition map = content.map(mapId);
        MapTrace trace = MapTrace.of(map);
        List<WaveDefinition> waves = content.loadWaves(mapId);
        MapLayout layout = trace.layout();
        EnemyPath path = trace.path();
        CommandLog log = new CommandLog();
        MatchTicker ticker = new MatchTicker(layout, path, waves, map.startingBits(), log, new DomainEventPublisher());
        List<TowerPlan> pending = new ArrayList<>(List.of(plan));

        while (!ticker.isOver() && ticker.tick() < TICK_LIMIT) {
            if (!pending.isEmpty()) {
                TowerPlan next = pending.get(0);
                if (ticker.match().canPlaceTower(next.kind(), next.at())) {
                    log.record(new PlaceTowerCommand(ticker.tick(), next.kind(), next.at()));
                    pending.remove(0);
                }
            }
            ticker.advance();
        }
        return log;
    }

    private record TowerPlan(TowerKind kind, GridPosition at) {
        static TowerPlan of(TowerKind kind, int x, int y) {
            return new TowerPlan(kind, new GridPosition(x, y));
        }
    }

    @Test
    void treehouseGrove_referenceDefense_clearsEveryWave() {
        MatchResult result = play("treehouse-grove", treehouseGroveDefense());

        assertThat(result.wavesCleared()).isEqualTo(8);
    }

    @Test
    void treehouseGrove_referenceDefense_keepsTheNodeStanding() {
        MatchResult result = play("treehouse-grove", treehouseGroveDefense());

        assertThat(result.nodeIntegrity()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void treehouseGrove_withNoDefense_losesBeforeTheLastWave() {
        MatchResult result = play("treehouse-grove", new CommandLog());

        assertThat(result.wavesCleared()).isLessThan(8);
    }

    @Test
    void rootCellar_referenceDefense_clearsEveryWave() {
        MatchResult result = play("root-cellar", rootCellarDefense());

        assertThat(result.wavesCleared()).isEqualTo(8);
    }

    @Test
    void rootCellar_referenceDefense_keepsTheNodeStanding() {
        MatchResult result = play("root-cellar", rootCellarDefense());

        assertThat(result.nodeIntegrity()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void rootCellar_withNoDefense_losesBeforeTheLastWave() {
        MatchResult result = play("root-cellar", new CommandLog());

        assertThat(result.wavesCleared()).isLessThan(8);
    }

    @Test
    void canopyUplink_referenceDefense_clearsEveryWave() {
        MatchResult result = play("canopy-uplink", canopyUplinkDefense());

        assertThat(result.wavesCleared()).isEqualTo(8);
    }

    @Test
    void canopyUplink_referenceDefense_keepsTheNodeStanding() {
        MatchResult result = play("canopy-uplink", canopyUplinkDefense());

        assertThat(result.nodeIntegrity()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void canopyUplink_withNoDefense_losesBeforeTheLastWave() {
        MatchResult result = play("canopy-uplink", new CommandLog());

        assertThat(result.wavesCleared()).isLessThan(8);
    }

    private CommandLog treehouseGroveDefense() {
        return defense("treehouse-grove",
                TowerPlan.of(TowerKind.SPIKE_WALL, 3, 2),
                TowerPlan.of(TowerKind.SCANNER_LENS, 3, 4),
                TowerPlan.of(TowerKind.SPIKE_WALL, 5, 4),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 6, 3),
                TowerPlan.of(TowerKind.SCANNER_LENS, 9, 3),
                TowerPlan.of(TowerKind.SPIKE_WALL, 9, 5),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 9, 1),
                TowerPlan.of(TowerKind.SPIKE_WALL, 11, 4),
                TowerPlan.of(TowerKind.SCANNER_LENS, 6, 6),
                TowerPlan.of(TowerKind.SPIKE_WALL, 2, 0));
    }

    private CommandLog rootCellarDefense() {
        return defense("root-cellar",
                TowerPlan.of(TowerKind.SPIKE_WALL, 3, 1),
                TowerPlan.of(TowerKind.SCANNER_LENS, 5, 1),
                TowerPlan.of(TowerKind.SPIKE_WALL, 1, 1),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 3, 3),
                TowerPlan.of(TowerKind.SCANNER_LENS, 5, 3),
                TowerPlan.of(TowerKind.SPIKE_WALL, 4, 5),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 6, 5),
                TowerPlan.of(TowerKind.SPIKE_WALL, 8, 6),
                TowerPlan.of(TowerKind.SCANNER_LENS, 0, 6));
    }

    private CommandLog canopyUplinkDefense() {
        return defense("canopy-uplink",
                TowerPlan.of(TowerKind.SPIKE_WALL, 3, 0),
                TowerPlan.of(TowerKind.SCANNER_LENS, 5, 0),
                TowerPlan.of(TowerKind.SPIKE_WALL, 1, 0),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 7, 0),
                TowerPlan.of(TowerKind.SCANNER_LENS, 3, 2),
                TowerPlan.of(TowerKind.SPIKE_WALL, 5, 2),
                TowerPlan.of(TowerKind.TRAFFIC_VALVE, 7, 2),
                TowerPlan.of(TowerKind.SPIKE_WALL, 2, 6));
    }
}
