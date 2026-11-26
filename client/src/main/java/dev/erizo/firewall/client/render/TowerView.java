package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.Tower;

/** Draws one placed tower at its tile, reading the tower's kind and position. */
public final class TowerView {

    private final ModelInstance instance;

    public TowerView(Tower tower, AssetCatalog catalog) {
        this.instance = new ModelInstance(catalog.model(UnitModelIds.towerModel(tower.kind())));
        WorldPoint point = WorldPoint.ofGrid(tower.position());
        instance.transform.setToTranslation(point.x(), point.y(), point.z());
    }

    /** Draws the tower with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }
}
