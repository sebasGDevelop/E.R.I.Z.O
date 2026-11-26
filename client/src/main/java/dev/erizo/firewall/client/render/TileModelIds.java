package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.TileType;
import java.util.Map;

/** The asset ids used to render each tile type and the Central Node model. */
public final class TileModelIds {

    public static final String NODE_MODEL = "node.central";

    private static final Map<TileType, String> TILE_MODELS = Map.of(
            TileType.PATH, "tile.path",
            TileType.BUILD, "tile.build",
            TileType.BLOCKED, "tile.blocked",
            TileType.SPAWN, "tile.spawn",
            TileType.NODE, "tile.node");

    private TileModelIds() {
    }

    /** The ground tile model id for the given tile type. */
    public static String tileModel(TileType type) {
        return TILE_MODELS.get(type);
    }
}
