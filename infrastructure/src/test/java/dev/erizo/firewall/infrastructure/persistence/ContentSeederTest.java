package dev.erizo.firewall.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@Import(PersistenceConfiguration.class)
@TestPropertySource(properties = "erizo.content.root=seed-content")
class ContentSeederTest {

    @Autowired
    private ContentSeeder seeder;

    @Autowired
    private JpaContentSource content;

    @Autowired
    private MapRows mapRows;

    @Autowired
    private WaveRows waveRows;

    @Autowired
    private TrainingAgentRows trainingAgentRows;

    @BeforeEach
    void seed() {
        seeder.seed();
    }

    @Test
    void seed_storesOnlyTheValidLevels() {
        assertThat(content.maps()).extracting(MapDefinition::id).containsExactly("seed-bare", "seed-grove");
    }

    @Test
    void seed_returnsTheLevelsItStored() {
        assertThat(seeder.seed()).containsExactly("seed-bare", "seed-grove");
    }

    @Test
    void seed_mapWithoutBuildSpots_isRefused() {
        assertThatThrownBy(() -> content.map("seed-no-spots")).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void seed_mapOfTheWrongSize_isRefused() {
        assertThatThrownBy(() -> content.map("seed-short")).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void seed_wavesWithAnUnknownBug_refuseTheLevel() {
        assertThatThrownBy(() -> content.map("seed-strange-bugs")).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void seed_keepsEveryFieldOfTheMap() {
        MapDefinition fromFile = new JsonContentSource("seed-content").map("seed-grove");

        assertThat(content.map("seed-grove")).isEqualTo(fromFile);
    }

    @Test
    void seed_keepsTheDifficulty() {
        assertThat(content.map("seed-bare").difficulty()).isEqualTo(Difficulty.MEDIUM);
    }

    @Test
    void seed_storesTheWavesInOrder() {
        assertThat(content.loadWaves("seed-grove")).extracting(WaveDefinition::number).containsExactly(1, 2);
    }

    @Test
    void seed_storesTheTrainingAgentsScoredByTheScoreRules() {
        assertThat(content.findByMap("seed-grove")).contains(
                LeaderboardEntry.trainingAgent("Agent Sprout", "seed-grove", 2, 15, 2 * 500 + 15 * 100 + 40));
    }

    @Test
    void seed_levelWithoutSeedFile_hasNoTrainingAgents() {
        assertThat(content.findByMap("seed-bare")).isEmpty();
    }

    @Test
    void seed_runTwice_replacesTheContentInsteadOfDuplicatingIt() {
        seeder.seed();

        assertThat(trainingAgentRows.count()).isEqualTo(2);
    }

    @Test
    void seed_bundledContent_storesTheThreeLevelsWithTheirTrainingAgents() {
        new ContentSeeder("content", mapRows, waveRows, trainingAgentRows).seed();

        assertThat(content.findByMap("treehouse-grove")).hasSize(11).allMatch(LeaderboardEntry::trainingAgent);
    }
}
