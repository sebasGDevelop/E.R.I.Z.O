package dev.erizo.firewall.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryContentSourcesTest {

    private static MapDefinition map(String id) {
        return new MapDefinition(id, "Level " + id, List.of());
    }

    @Test
    void maps_storedOutOfOrder_areListedById() {
        InMemoryMapSource source = new InMemoryMapSource(map("root-cellar"), map("canopy-uplink"));

        List<MapDefinition> maps = source.maps();

        assertThat(maps).extracting(MapDefinition::id).containsExactly("canopy-uplink", "root-cellar");
    }

    @Test
    void map_withUnknownId_isRejected() {
        InMemoryMapSource source = new InMemoryMapSource(map("root-cellar"));

        assertThatThrownBy(() -> source.map("sunflower-field")).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void loadWaves_forAMapWithoutWaves_isRejected() {
        InMemoryWaveSource source = new InMemoryWaveSource();

        assertThatThrownBy(() -> source.loadWaves("root-cellar")).isInstanceOf(UnknownMapException.class);
    }
}
