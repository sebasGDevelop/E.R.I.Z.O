package dev.erizo.firewall.client.assets;

import java.util.Map;
import java.util.function.Function;

/** The kinds of asset an id can resolve to, each knowing its section of the manifest. */
public enum AssetKind {
    MODEL(AssetManifest::models),
    ICON(AssetManifest::icons),
    SOUND(AssetManifest::sounds),
    FONT(AssetManifest::fonts);

    private final Function<AssetManifest, Map<String, String>> section;

    AssetKind(Function<AssetManifest, Map<String, String>> section) {
        this.section = section;
    }

    /** The id-to-path entries this kind owns in the given manifest. */
    public Map<String, String> pathsIn(AssetManifest manifest) {
        return section.apply(manifest);
    }
}
