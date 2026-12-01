package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.MatchTicker;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdvanceTickUseCaseTest {

    private static final int TICK_LIMIT = 5_000;

    private static MatchTicker startOneWormyMatch() {
        MapDefinition map = new MapDefinition("test-grove", "Test Grove", List.of(
                "S..........N",
                "BBBBBBBBBBBB",
                "############",
                "############",
                "############",
                "############",
                "############",
                "############"));
        List<WaveDefinition> waves = List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
        return new StartMatchUseCase(map, waves).start(new CommandLog(), new DomainEventPublisher());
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
