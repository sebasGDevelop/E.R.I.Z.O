package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.EnemyKind;

/** Draws one enemy, interpolating between tick positions and facing its direction of travel. */
public final class EnemyView {

    private final ModelInstance instance;

    public EnemyView(EnemyKind kind, AssetCatalog catalog) {
        this.instance = new ModelInstance(catalog.model(UnitModelIds.enemyModel(kind)));
    }

    /** Places the model a fraction alpha between its previous and current tick positions. */
    public void moveTo(WorldPoint previous, WorldPoint current, double alpha) {
        WorldPoint point = previous.interpolateTo(current, alpha);
        instance.transform.setToRotation(0f, 1f, 0f, Facing.yawDegrees(previous, current));
        instance.transform.setTranslation(point.x(), point.y(), point.z());
    }

    /** Draws the enemy with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }
}
