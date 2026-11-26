package dev.erizo.firewall.client.assets;

import java.util.Map;
import java.util.Optional;

/**
 * Maps asset ids to their files for each asset kind, parsed from manifest.json.
 */
public record AssetManifest(
        Map<String, String> models,
        Map<String, String> icons,
        Map<String, String> sounds,
        Map<String, String> fonts) {

    public AssetManifest {
        models = Map.copyOf(models);
        icons = Map.copyOf(icons);
        sounds = Map.copyOf(sounds);
        fonts = Map.copyOf(fonts);
    }

    /** The file path registered for the given id, empty when the id is unknown. */
    public Optional<String> path(AssetKind kind, String id) {
        return Optional.ofNullable(kind.pathsIn(this).get(id));
    }
}
