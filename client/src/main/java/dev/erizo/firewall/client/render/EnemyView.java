package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.EnemyKind;

/** Draws one enemy at a world point, turned to face its direction of travel. */
public final class EnemyView {

    private final ModelInstance instance;
    private int health;
    private float hit;
    private boolean disguised;

    public EnemyView(EnemyKind kind, AssetCatalog catalog) {
        health = kind.stats().health();
        disguised = kind.startsDisguised();
        this.instance = new ModelInstance(catalog.model(UnitModelIds.enemyModel(kind)));
    }

    /** Places the model at the point, turned to the given yaw around the vertical axis. */
    public void place(WorldPoint at, float yawDegrees) {
        instance.transform.setToRotation(0f, 1f, 0f, yawDegrees);
        instance.transform.setTranslation(at.x(), at.y(), at.z());
    }

    void animate(Enemy enemy, WorldPoint at, float delta, WorldOverlay overlay) {
        hit = Math.max(0f, hit - delta * 6f);
        if (enemy.health() < health) {
            hit = 1f;
            overlay.burst(at, Color.ORANGE, 0.38f);
        }
        if (disguised && enemy.canBeTargeted()) {
            overlay.burst(at, Color.CYAN, 0.5f);
            disguised = false;
        }
        if (disguised) {
            instance.transform.scale(0.76f, 0.76f, 0.76f);
        }
        health = enemy.health();
        float stride = MathUtils.sin((float) enemy.progress() * 13f);
        instance.transform.translate(0f, 0.06f * Math.abs(stride) + 0.1f * hit, 0f);
        if (enemy.kind() == EnemyKind.WORMY) {
            instance.transform.scale(1f, 1f - stride * 0.11f, 1f + stride * 0.16f);
        } else {
            instance.transform.rotate(Vector3.Z, stride * 8f);
        }
        instance.transform.rotate(Vector3.X, -hit * 21f);
    }

    /** Draws the enemy with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }
}
