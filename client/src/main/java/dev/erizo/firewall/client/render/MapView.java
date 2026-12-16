package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.math.Vector3;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;

/** Builds and draws the 12x8 tile grid and the Central Node from the current map layout. */
public final class MapView {

    private ModelInstance nest;
    private boolean showNest;
    private final List<ModelInstance> tiles = new ArrayList<>();

    public MapView(MapLayout map, AssetCatalog catalog) {
        build(map, catalog);
    }

    public void showNest(boolean visible) {
        showNest = visible;
    }

    /** Draws every tile and the node model with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        for (ModelInstance tile : tiles) {
            batch.render(tile, environment);
        }
        if (showNest && nest != null) {
            batch.render(nest, environment);
        }
    }

    private void build(MapLayout map, AssetCatalog catalog) {
        ModelInstance garden = new ModelInstance(catalog.model("world.garden"));
        garden.transform.setToTranslation((map.width() - 1) / 2f, 0f, (map.height() - 1) / 2f)
                .scale(map.width() / 12f, 1f, map.height() / 8f);
        tiles.add(garden);
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                addTile(map, catalog, new GridPosition(x, y));
            }
        }
    }

    private void addTile(MapLayout map, AssetCatalog catalog, GridPosition position) {
        TileType type = map.tileAt(position);
        int variant = Math.floorMod(position.x() * 13 + position.y() * 19 + position.x() * position.y(), 11);
        String modelId = TileModelIds.tileModel(type);
        if (type == TileType.BLOCKED && variant > 1) {
            modelId = variant == 4 ? "world.flowers" : "world.grass";
        }
        ModelInstance tile = instanceAt(catalog, modelId, position);
        tile.transform.rotate(Vector3.Y, 90f * (variant % 4));
        tiles.add(tile);
        if (type == TileType.SPAWN) {
            nest = instanceAt(catalog, "world.nest", position);
            nest.transform.translate(-0.36f, 0.04f, -0.24f);
        }
        if (type == TileType.NODE) {
            tiles.add(instanceAt(catalog, TileModelIds.NODE_MODEL, position));
        }
    }

    private ModelInstance instanceAt(AssetCatalog catalog, String modelId, GridPosition position) {
        WorldPoint point = WorldPoint.ofGrid(position);
        ModelInstance instance = new ModelInstance(catalog.model(modelId));
        instance.transform.setToTranslation(point.x(), point.y(), point.z());
        return instance;
    }
}
