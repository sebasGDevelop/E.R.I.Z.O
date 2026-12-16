package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import java.util.ArrayList;
import java.util.List;

/** Builds small matches for tests: a tile layout with build spots, its waves and starting bits. */
final class MatchFixture {

    static final List<String> STRAIGHT_CABLE = List.of(
            "############",
            "S..........N",
            "BBBBBBBBBBBB",
            "############",
            "############",
            "############",
            "############",
            "############");

    static final List<String> LONG_CABLE = List.of(
            "S..........B",
            "BBBBBBBBBB.B",
            "N..........B",
            "############",
            "############",
            "############",
            "############",
            "############");

    private List<String> rows;
    private final List<WaveDefinition> waves;
    private int startingBits;
    private DomainEventPublisher events;

    private MatchFixture(List<String> rows) {
        this.rows = rows;
        this.waves = new ArrayList<>();
        this.startingBits = MapDefinition.DEFAULT_STARTING_BITS;
        this.events = new DomainEventPublisher();
    }

    /** A fixture on an 11-tile straight path along row 1 with a row of build spots below it. */
    static MatchFixture straightCable() {
        return new MatchFixture(STRAIGHT_CABLE);
    }

    /** A fixture on a 22-tile path that runs along row 0 and back along row 2. */
    static MatchFixture longCable() {
        return new MatchFixture(LONG_CABLE);
    }

    /** Replaces the tile rows, written with the level content symbols. */
    MatchFixture withRows(String... tileRows) {
        this.rows = List.of(tileRows);
        return this;
    }

    /** Adds the next wave, numbered in order, made of the given groups. */
    MatchFixture withWave(WaveGroupDefinition... groups) {
        waves.add(new WaveDefinition(waves.size() + 1, List.of(groups)));
        return this;
    }

    MatchFixture withStartingBits(int bits) {
        this.startingBits = bits;
        return this;
    }

    MatchFixture publishingTo(DomainEventPublisher publisher) {
        this.events = publisher;
        return this;
    }

    /** A group of enemies of one type released at the given interval after the given delay. */
    static WaveGroupDefinition group(String enemyType, int count, int intervalTicks, int delayTicks) {
        return new WaveGroupDefinition(enemyType, count, intervalTicks, delayTicks);
    }

    /** Walks an enemy the given number of ticks along its path. */
    static Enemy walked(Enemy enemy, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            enemy.advance();
        }
        return enemy;
    }

    /** Moves the match's enemies the given number of ticks, with no towers acting. */
    static void advanceEnemies(DefenseMatch match, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            match.advanceEnemies();
        }
    }

    MapTrace trace() {
        return MapTrace.of(new MapDefinition("fixture-grove", "Fixture Grove", rows));
    }

    MapLayout map() {
        return trace().layout();
    }

    EnemyPath path() {
        return trace().path();
    }

    List<WaveDefinition> waves() {
        return List.copyOf(waves);
    }

    /** A started match on the fixture's layout, waves, starting bits and publisher. */
    DefenseMatch match() {
        MapTrace trace = trace();
        return DefenseMatch.start(trace.layout(), trace.path(), waves(), startingBits, events);
    }

    /** A ticker running the fixture's match against the given command log. */
    MatchTicker ticker(CommandLog commandLog) {
        MapTrace trace = trace();
        return new MatchTicker(trace.layout(), trace.path(), waves(), startingBits, commandLog, events);
    }
}
