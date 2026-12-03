package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.shared.Seed;
import java.util.List;

/** Replays a match from its seed, wave set and command log to a final result. */
public final class MatchReplay {

    private final MapLayout map;
    private final EnemyPath path;
    private final List<WaveDefinition> waveDefinitions;

    public MatchReplay(MapLayout map, EnemyPath path, List<WaveDefinition> waveDefinitions) {
        this.map = map;
        this.path = path;
        this.waveDefinitions = List.copyOf(waveDefinitions);
    }

    /** Runs the whole match deterministically, publishing nothing, and returns its result. */
    public MatchResult run(Seed seed, CommandLog commandLog) {
        return run(seed, commandLog, new DomainEventPublisher());
    }

    /** Runs the whole match deterministically through the given publisher. */
    public MatchResult run(Seed seed, CommandLog commandLog, DomainEventPublisher events) {
        return run(seed, commandLog, Bits.STARTING_AMOUNT, events);
    }

    /** Runs the whole match deterministically with the given starting bits, publishing nothing. */
    public MatchResult run(Seed seed, CommandLog commandLog, int startingBits) {
        return run(seed, commandLog, startingBits, new DomainEventPublisher());
    }

    /** Runs the whole match deterministically with the given starting bits through the given publisher. */
    public MatchResult run(Seed seed, CommandLog commandLog, int startingBits, DomainEventPublisher events) {
        MatchTicker ticker = new MatchTicker(map, path, waveDefinitions, startingBits, commandLog, events);
        while (!ticker.isOver()) {
            ticker.advance();
        }
        return ticker.result();
    }
}
