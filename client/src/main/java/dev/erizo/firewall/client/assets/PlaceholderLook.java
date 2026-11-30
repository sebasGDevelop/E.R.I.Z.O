package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.graphics.Color;
import java.util.Map;

/**
 * How the stand-in for a missing model looks: its shape, color and size, and where its bottom sits.
 * Units stand on the ground; tiles sink below it so their top is the ground.
 */
public record PlaceholderLook(PlaceholderShape shape, Color color, float width, float height, float bottom) {

    private static final float TILE_WIDTH = 0.96f;
    private static final float TILE_HEIGHT = 0.1f;

    private static final Map<String, PlaceholderLook> BY_ID = Map.ofEntries(
            Map.entry("tile.path", tile(new Color(0.62f, 0.48f, 0.33f, 1f), TILE_HEIGHT)),
            Map.entry("tile.build", tile(new Color(0.46f, 0.68f, 0.40f, 1f), TILE_HEIGHT)),
            Map.entry("tile.blocked", tile(new Color(0.36f, 0.36f, 0.40f, 1f), 0.4f)),
            Map.entry("tile.spawn", tile(new Color(0.85f, 0.34f, 0.30f, 1f), TILE_HEIGHT)),
            Map.entry("tile.node", tile(new Color(0.30f, 0.50f, 0.85f, 1f), TILE_HEIGHT)),
            Map.entry("node.central", unit(PlaceholderShape.BOX, new Color(0.40f, 0.62f, 0.95f, 1f), 0.7f, 1.0f)),
            Map.entry("tower.spike-wall", tower(new Color(0.55f, 0.55f, 0.58f, 1f), 0.8f)),
            Map.entry("tower.scanner-lens", tower(new Color(0.25f, 0.70f, 0.70f, 1f), 1.3f)),
            Map.entry("tower.honeypot", tower(new Color(0.90f, 0.72f, 0.20f, 1f), 0.6f)),
            Map.entry("tower.traffic-valve", tower(new Color(0.30f, 0.45f, 0.85f, 1f), 1.0f)),
            Map.entry("enemy.wormy", enemy(new Color(0.95f, 0.55f, 0.50f, 1f), 0.5f)),
            Map.entry("enemy.trojy", enemy(new Color(0.90f, 0.50f, 0.15f, 1f), 0.7f)),
            Map.entry("enemy.phisher", enemy(new Color(0.65f, 0.40f, 0.85f, 1f), 0.55f)),
            Map.entry("enemy.buzz-cloud-member", enemy(new Color(0.95f, 0.90f, 0.35f, 1f), 0.25f)),
            Map.entry("agent.mascot", unit(PlaceholderShape.SPHERE, new Color(0.55f, 0.40f, 0.30f, 1f), 0.6f, 0.8f)));

    /** The look for a model id: a known id has its own look, other ids fall back by category. */
    public static PlaceholderLook forModelId(String id) {
        PlaceholderLook known = BY_ID.get(id);
        if (known != null) {
            return known;
        }
        if (id.startsWith("tower.")) {
            return tower(Color.GRAY, 1.0f);
        }
        if (id.startsWith("enemy.")) {
            return enemy(Color.SALMON, 0.6f);
        }
        return tile(Color.LIGHT_GRAY, TILE_HEIGHT);
    }

    /** The height of the model's center above the ground. */
    public float centerY() {
        return bottom + height / 2f;
    }

    private static PlaceholderLook tile(Color color, float height) {
        return new PlaceholderLook(PlaceholderShape.BOX, color, TILE_WIDTH, height, -TILE_HEIGHT);
    }

    private static PlaceholderLook tower(Color color, float height) {
        return unit(PlaceholderShape.CYLINDER, color, 0.7f, height);
    }

    private static PlaceholderLook enemy(Color color, float size) {
        return unit(PlaceholderShape.SPHERE, color, size, size);
    }

    private static PlaceholderLook unit(PlaceholderShape shape, Color color, float width, float height) {
        return new PlaceholderLook(shape, color, width, height, 0f);
    }
}
