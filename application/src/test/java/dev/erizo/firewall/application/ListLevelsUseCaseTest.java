package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.content.WaveSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListLevelsUseCaseTest {

    private static final List<String> ROWS = List.of(
            "S..........N",
            "BBBBBBBBBBBB",
            "############",
            "############",
            "############",
            "############",
            "############",
            "############");

    private final ListLevelsUseCase useCase = new ListLevelsUseCase(new FakeMaps(), new FakeWaves());

    @Test
    void list_ordersLevelsFromEasiestToHardest() {
        assertThat(useCase.list()).extracting(LevelSummary::id)
                .containsExactly("easy-level", "medium-level", "hard-level");
    }

    @Test
    void list_carriesTheName() {
        assertThat(useCase.list().get(0).name()).isEqualTo("Easy Level");
    }

    @Test
    void list_countsEachLevelsWaves() {
        assertThat(useCase.list().get(0).waveCount()).isEqualTo(2);
    }

    private static MapDefinition level(String id, String name, Difficulty difficulty) {
        return new MapDefinition(id, name, difficulty, 100, id, ROWS, List.of());
    }

    private static final class FakeMaps implements MapSource {
        @Override
        public List<MapDefinition> maps() {
            return List.of(
                    level("hard-level", "Hard Level", Difficulty.HARD),
                    level("easy-level", "Easy Level", Difficulty.EASY),
                    level("medium-level", "Medium Level", Difficulty.MEDIUM));
        }

        @Override
        public MapDefinition map(String mapId) {
            return maps().stream().filter(map -> map.id().equals(mapId)).findFirst().orElseThrow();
        }
    }

    private static final class FakeWaves implements WaveSource {
        @Override
        public List<WaveDefinition> loadWaves(String mapId) {
            WaveDefinition wave = new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0)));
            return List.of(wave, new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))));
        }
    }
}
