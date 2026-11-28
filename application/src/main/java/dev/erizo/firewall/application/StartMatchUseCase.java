package dev.erizo.firewall.application;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchTicker;
import java.util.List;

/** Starts a live match on the map with the given waves, ready to be advanced tick by tick. */
public final class StartMatchUseCase {

    private final MapLayout map;
    private final EnemyPath path;
    private final List<WaveDefinition> waves;

    public StartMatchUseCase(MapLayout map, EnemyPath path, List<WaveDefinition> waves) {
        this.map = map;
        this.path = path;
        this.waves = List.copyOf(waves);
    }

    /** A new match at tick zero that applies the log's commands and publishes through the publisher. */
    public MatchTicker start(CommandLog commandLog, DomainEventPublisher events) {
        return new MatchTicker(map, path, waves, commandLog, events);
    }
}
