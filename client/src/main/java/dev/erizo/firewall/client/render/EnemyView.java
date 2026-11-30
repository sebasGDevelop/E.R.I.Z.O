package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.EnemyKind;

/** Draws one enemy at a world point, turned to face its direction of travel. */
public final class EnemyView {

    private final ModelInstance instance;

    public EnemyView(EnemyKind kind, AssetCatalog catalog) {
        this.instance = new ModelInstance(catalog.model(UnitModelIds.enemyModel(kind)));
    }

    /** Places the model at the point, turned to the given yaw around the vertical axis. */
    public void place(WorldPoint at, float yawDegrees) {
        instance.transform.setToRotation(0f, 1f, 0f, yawDegrees);
        instance.transform.setTranslation(at.x(), at.y(), at.z());
    }

    /** Draws the enemy with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }
}
