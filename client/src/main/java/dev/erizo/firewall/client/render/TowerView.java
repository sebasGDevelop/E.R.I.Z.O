package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import dev.erizo.firewall.defense.TowerKind;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.Tower;

/** Draws one placed tower at its tile, reading the tower's kind and position. */
public final class TowerView {

    private final ModelInstance instance;
    private final Tower tower;
    private final Color pulse = new Color();
    private float pulseAge = 1f;
    private final WorldPoint point;
    private float age;
    private float bounce;
    private boolean ready = true;
    private int upgrades;

    public TowerView(Tower tower, AssetCatalog catalog) {
        this.tower = tower;
        this.instance = new ModelInstance(catalog.model(UnitModelIds.towerModel(tower.kind())));
        point = WorldPoint.ofGrid(tower.position());
        instance.transform.setToTranslation(point.x(), point.y(), point.z());
    }

    void animate(float delta, boolean hovered, WorldOverlay overlay) {
        age += delta;
        pulseAge = Math.min(1f, pulseAge + delta / 0.65f);
        bounce = Math.max(0f, bounce - delta * 5f);
        if (ready && !tower.isReady()) {
            bounce = 1f;
            if (tower.kind() == TowerKind.TRAFFIC_VALVE) {
                pulseAge = 0;
                overlay.burst(point, Color.VIOLET, 0.65f);
            }
        }
        ready = tower.isReady();
        if (tower.upgradeCount() > upgrades) {
            overlay.burst(point, Color.GOLD, 0.6f);
            age = 0f;
        }
        upgrades = tower.upgradeCount();
        float phase = age * 3f + point.x() + point.z() * 2f;
        float pop = MathUtils.sin(Math.min(age / 0.34f, 1f) * MathUtils.PI);
        float size = (hovered ? 1.09f : 1f) + pop * 0.14f;
        float stretch = 0.035f * MathUtils.sin(phase) - 0.18f * bounce;
        instance.transform.setToTranslation(point.x(), pop * 0.19f, point.z())
                .rotate(Vector3.Y, 5f * MathUtils.sin(phase * 0.6f))
                .scale(size - stretch * 0.5f, size + stretch, size - stretch * 0.5f);
    }

    void drawAura(RangeDecal decal, Camera camera) {
        if (tower.kind() == TowerKind.HONEYPOT) {
            float phase = (age * 0.52f) % 1f;
            pulse.set(1f, 0.73f, 0.08f, 0.45f * MathUtils.sin(phase * MathUtils.PI));
            double radius = 0.25 + (tower.rangeTiles() - 0.25) * phase;
            decal.drawRing(camera, point, radius - 0.055, radius, pulse);
        } else if (pulseAge < 1f) {
            double radius = 0.3 + (tower.rangeTiles() - 0.3) * pulseAge;
            pulse.set(0.72f, 0.33f, 1f, 0.88f * (1f - pulseAge));
            decal.drawRing(camera, point, radius - 0.19, radius, pulse);
        }
    }

    /** Draws the tower with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }
}
