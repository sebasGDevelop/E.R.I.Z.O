package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class AssetManifestTest {

    private final AssetManifest manifest = new AssetManifest(
            Map.of("tower.spike-wall", "m.glb"),
            Map.of("icon.hud.bits", "i.png"),
            Map.of("sfx.ui.click", "s.ogg"),
            Map.of("font.body", "f.ttf"));

    @Test
    void path_resolvesFontId() {
        assertThat(manifest.path(AssetKind.FONT, "font.body")).contains("f.ttf");
    }

    @Test
    void path_doesNotLeakBetweenKinds() {
        assertThat(manifest.path(AssetKind.MODEL, "font.body")).isEmpty();
    }
}
