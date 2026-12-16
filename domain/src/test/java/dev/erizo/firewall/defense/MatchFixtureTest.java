package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchFixtureTest {

    @Test
    void path_onStraightCable_runsElevenTiles() {
        MatchFixture fixture = MatchFixture.straightCable();

        EnemyPath path = fixture.path();

        assertThat(path.length()).isEqualTo(11.0);
    }

    @Test
    void match_onStraightCable_acceptsATowerOnABuildSpot() {
        DefenseMatch match = MatchFixture.straightCable().match();

        match.placeTower(TowerKind.SPIKE_WALL, new GridPosition(4, 2));

        assertThat(match.towerAt(new GridPosition(4, 2))).isPresent();
    }

    @Test
    void match_withStartingBits_startsWithThem() {
        MatchFixture fixture = MatchFixture.straightCable().withStartingBits(150);

        DefenseMatch match = fixture.match();

        assertThat(match.bits().amount()).isEqualTo(150);
    }

    @Test
    void withWave_addedTwice_numbersTheWavesInOrder() {
        MatchFixture fixture = MatchFixture.straightCable()
                .withWave(MatchFixture.group("wormy", 1, 0, 0))
                .withWave(MatchFixture.group("trojy", 1, 0, 0));

        List<Integer> numbers = fixture.waves().stream().map(wave -> wave.number()).toList();

        assertThat(numbers).containsExactly(1, 2);
    }

    @Test
    void ticker_withOneWormyWaveAndNoDefense_leaksTheWormy() {
        RecordingEventPublisher events = new RecordingEventPublisher();
        MatchTicker ticker = MatchFixture.straightCable()
                .withWave(MatchFixture.group("wormy", 1, 0, 0))
                .publishingTo(events.publisher())
                .ticker(new CommandLog());

        while (!ticker.isOver()) {
            ticker.advance();
        }

        assertThat(events.eventsOf(NodeDamaged.class)).isNotEmpty();
    }

    @Test
    void nextInt_withFixedValues_repeatsThemBelowTheBound() {
        FixedRandomSource random = new FixedRandomSource(3, 7);

        List<Integer> drawn = List.of(random.nextInt(5), random.nextInt(5), random.nextInt(5));

        assertThat(drawn).containsExactly(3, 2, 3);
    }
}
