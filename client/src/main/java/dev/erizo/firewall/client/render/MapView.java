package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Environment;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;

/** Builds and draws the 12x8 tile grid and the Central Node from the current map layout. */
public final class MapView {

    private final List<ModelInstance> tiles = new ArrayList<>();

    public MapView(MapLayout map, AssetCatalog catalog) {
        build(map, catalog);
    }

    /** Draws every tile and the node model with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        for (ModelInstance tile : tiles) {
            batch.render(tile, environment);
        }
    }

    private void build(MapLayout map, AssetCatalog catalog) {
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                addTile(map, catalog, new GridPosition(x, y));
            }
        }
    }

    private void addTile(MapLayout map, AssetCatalog catalog, GridPosition position) {
        TileType type = map.tileAt(position);
        tiles.add(instanceAt(catalog, TileModelIds.tileModel(type), position));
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
