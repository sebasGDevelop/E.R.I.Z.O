package dev.erizo.firewall.application;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.defense.CommandLog;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.MatchTicker;
import java.util.List;

/** Starts a live match on the map with the given waves, ready to be advanced tick by tick. */
public final class StartMatchUseCase {

    private final MapLayout layout;
    private final EnemyPath path;
    private final List<WaveDefinition> waves;
    private final int startingBits;

    public StartMatchUseCase(MapDefinition map, List<WaveDefinition> waves) {
        MapTrace trace = MapTrace.of(map);
        this.layout = trace.layout();
        this.path = trace.path();
        this.waves = List.copyOf(waves);
        this.startingBits = map.startingBits();
    }

    /** A new match at tick zero that applies the log's commands and publishes through the publisher. */
    public MatchTicker start(CommandLog commandLog, DomainEventPublisher events) {
        return new MatchTicker(layout, path, waves, startingBits, commandLog, events);
    }

    /** The tile grid the match is played on. */
    public MapLayout layout() {
        return layout;
    }

    /** The path enemies walk on this map. */
    public EnemyPath path() {
        return path;
    }
}
