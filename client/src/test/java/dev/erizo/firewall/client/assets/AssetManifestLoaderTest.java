package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class AssetManifestLoaderTest {

    private final AssetManifestLoader loader = new AssetManifestLoader();

    private static InputStream json(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void load_withRegisteredModel_resolvesItsPath() {
        AssetManifest manifest = loader.load(json(
                "{\"models\":{\"tower.spike-wall\":\"models/towers/tower-spike-wall.glb\"}}"));

        assertThat(manifest.path(AssetKind.MODEL, "tower.spike-wall"))
                .contains("models/towers/tower-spike-wall.glb");
    }

    @Test
    void load_withRegisteredIcon_resolvesItsPath() {
        AssetManifest manifest = loader.load(json(
                "{\"icons\":{\"icon.hud.bits\":\"ui/icons/hud-bits.png\"}}"));

        assertThat(manifest.path(AssetKind.ICON, "icon.hud.bits"))
                .contains("ui/icons/hud-bits.png");
    }

    @Test
    void load_withUnknownId_resolvesEmpty() {
        AssetManifest manifest = loader.load(json("{\"models\":{}}"));

        assertThat(manifest.path(AssetKind.MODEL, "tower.unknown")).isEmpty();
    }

    @Test
    void load_withMalformedJson_returnsEmptyManifest() {
        AssetManifest manifest = loader.load(json("{ this is not json "));

        assertThat(manifest.path(AssetKind.MODEL, "tower.spike-wall")).isEmpty();
    }

    @Test
    void load_withNullStream_returnsEmptyManifest() {
        AssetManifest manifest = loader.load(null);

        assertThat(manifest.path(AssetKind.SOUND, "sfx.ui.click")).isEmpty();
    }

    @Test
    void load_keepsEachKindSeparate() {
        AssetManifest manifest = loader.load(json(
                "{\"models\":{\"a\":\"m.glb\"},\"sounds\":{\"a\":\"s.ogg\"}}"));

        assertThat(manifest.path(AssetKind.SOUND, "a")).contains("s.ogg");
    }
}
