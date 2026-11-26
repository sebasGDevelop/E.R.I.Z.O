package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads an AssetManifest from manifest.json, falling back to an empty manifest when it is unreadable.
 */
public final class AssetManifestLoader {

    private static final AssetManifest EMPTY =
            new AssetManifest(Map.of(), Map.of(), Map.of(), Map.of());

    private final JsonReader jsonReader = new JsonReader();

    /** The manifest parsed from the stream, or an empty manifest if it is missing or malformed. */
    public AssetManifest load(InputStream input) {
        if (input == null) {
            return EMPTY;
        }
        JsonValue root = parse(input);
        if (root == null || !root.isObject()) {
            return EMPTY;
        }
        return new AssetManifest(
                section(root, "models"),
                section(root, "icons"),
                section(root, "sounds"),
                section(root, "fonts"));
    }

    private JsonValue parse(InputStream input) {
        try {
            return jsonReader.parse(input);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private Map<String, String> section(JsonValue root, String name) {
        JsonValue node = root.get(name);
        if (node == null || !node.isObject()) {
            return Map.of();
        }
        Map<String, String> entries = new LinkedHashMap<>();
        for (JsonValue entry = node.child; entry != null; entry = entry.next) {
            entries.put(entry.name, entry.asString());
        }
        return entries;
    }
}
