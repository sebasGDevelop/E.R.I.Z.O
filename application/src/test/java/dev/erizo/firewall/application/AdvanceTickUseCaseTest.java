package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchTicker;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdvanceTickUseCaseTest {

    private static final int TICK_LIMIT = 5_000;

    private static MatchTicker startOneWormyMatch() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        List<GridPosition> steps = new ArrayList<>();
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            rows.get(0).set(x, TileType.PATH);
            steps.add(new GridPosition(x, 0));
        }
        rows.get(0).set(0, TileType.SPAWN);
        rows.get(0).set(MapLayout.WIDTH - 1, TileType.NODE);
        MapLayout map = MapLayout.fromRows(rows);
        List<WaveDefinition> waves = List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
        return new StartMatchUseCase(map, EnemyPath.over(map, steps), waves)
                .start(new CommandLog(), new DomainEventPublisher());
    }

    @Test
    void start_beginsAtTickZero() {
        assertThat(startOneWormyMatch().tick()).isZero();
    }

    @Test
    void advance_runningMatch_movesOneTick() {
        MatchTicker ticker = startOneWormyMatch();

        new AdvanceTickUseCase(ticker).advance();

        assertThat(ticker.tick()).isEqualTo(1);
    }

    @Test
    void advance_runningMatch_reportsItIsStillRunning() {
        boolean running = new AdvanceTickUseCase(startOneWormyMatch()).advance();

        assertThat(running).isTrue();
    }

    private static void playToTheEnd(AdvanceTickUseCase advanceTick, MatchTicker ticker) {
        boolean running = true;
        while (running && ticker.tick() < TICK_LIMIT) {
            running = advanceTick.advance();
        }
    }

    @Test
    void advance_afterTheMatchIsOver_doesNotMoveTheTick() {
        MatchTicker ticker = startOneWormyMatch();
        AdvanceTickUseCase advanceTick = new AdvanceTickUseCase(ticker);
        playToTheEnd(advanceTick, ticker);
        int endTick = ticker.tick();

        advanceTick.advance();

        assertThat(ticker.tick()).isEqualTo(endTick);
    }
}
