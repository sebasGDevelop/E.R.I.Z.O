package dev.erizo.firewall.client.assets;

/** Resolves a base model id to its themed variant when the manifest has one, else the base id. */
public final class ThemedModelIds {

    private ThemedModelIds() {
    }

    /** The id {@code <baseId>@<theme>} when the manifest holds it, otherwise {@code baseId}. */
    public static String resolve(String baseId, String theme, AssetManifest manifest) {
        if (theme == null || theme.isBlank()) {
            return baseId;
        }
        String themed = baseId + "@" + theme;
        return manifest.path(AssetKind.MODEL, themed).isPresent() ? themed : baseId;
    }
}
