package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ThemedModelIdsTest {

    private final AssetManifest manifest = new AssetManifest(
            Map.of(
                    "tile.path", "models/tiles/tile-path.glb",
                    "tile.path@root-cellar", "models/tiles/root-cellar/tile-path.glb"),
            Map.of(),
            Map.of(),
            Map.of());

    @Test
    void resolve_whenThemedModelExists_usesTheThemedId() {
        assertThat(ThemedModelIds.resolve("tile.path", "root-cellar", manifest))
                .isEqualTo("tile.path@root-cellar");
    }

    @Test
    void resolve_whenThemedModelMissing_fallsBackToTheBaseId() {
        assertThat(ThemedModelIds.resolve("tile.path", "canopy-uplink", manifest))
                .isEqualTo("tile.path");
    }

    @Test
    void resolve_withoutATheme_usesTheBaseId() {
        assertThat(ThemedModelIds.resolve("tile.path", "", manifest)).isEqualTo("tile.path");
    }
}
