package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import java.util.List;
import org.junit.jupiter.api.Test;

class FallbackContentSourceTest {

    private final JsonContentSource bundled = new JsonContentSource();

    private int remoteCalls;

    private final MapSource unreachableMaps = new MapSource() {
        @Override
        public List<MapDefinition> maps() {
            remoteCalls++;
            throw new ApiUnavailableException("down");
        }

        @Override
        public MapDefinition map(String mapId) {
            remoteCalls++;
            throw new ApiUnavailableException("down");
        }
    };

    private final WaveSource unreachableWaves = mapId -> {
        remoteCalls++;
        throw new ApiUnavailableException("down");
    };

    private final MapSource servedMaps = new MapSource() {
        @Override
        public List<MapDefinition> maps() {
            return List.of(bundled.map("root-cellar"));
        }

        @Override
        public MapDefinition map(String mapId) {
            return bundled.map("root-cellar");
        }
    };

    @Test
    void maps_apiAnswering_servesTheApiLevels() {
        FallbackContentSource content = new FallbackContentSource(servedMaps, bundled, bundled, bundled);

        assertThat(content.maps()).extracting(MapDefinition::id).containsExactly("root-cellar");
    }

    @Test
    void maps_apiUnreachable_servesTheBundledLevels() {
        FallbackContentSource content = new FallbackContentSource(unreachableMaps, unreachableWaves, bundled, bundled);

        assertThat(content.maps()).extracting(MapDefinition::id)
                .containsExactly("canopy-uplink", "root-cellar", "treehouse-grove");
    }

    @Test
    void loadWaves_apiUnreachable_servesTheBundledWaves() {
        FallbackContentSource content = new FallbackContentSource(unreachableMaps, unreachableWaves, bundled, bundled);

        assertThat(content.loadWaves("treehouse-grove")).hasSize(8);
    }

    @Test
    void afterTheApiWasUnreachable_theBundledContentIsUsedWithoutAskingAgain() {
        FallbackContentSource content = new FallbackContentSource(unreachableMaps, unreachableWaves, bundled, bundled);
        content.maps();

        content.map("treehouse-grove");
        content.loadWaves("treehouse-grove");

        assertThat(remoteCalls).isEqualTo(1);
    }

    @Test
    void isOffline_apiNotTriedYet_isFalse() {
        assertThat(new FallbackContentSource(unreachableMaps, unreachableWaves, bundled, bundled).isOffline()).isFalse();
    }
}
