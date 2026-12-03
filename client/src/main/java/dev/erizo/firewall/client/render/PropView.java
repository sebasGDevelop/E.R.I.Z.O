package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.content.PropPlacement;
import java.util.List;

/** Builds and draws a level's scenery props on their tiles, turned in quarter steps and themed. */
public final class PropView {

    private static final float QUARTER_TURN_DEGREES = 90f;

    private final List<ModelInstance> props;

    public PropView(List<PropPlacement> placements, String theme, AssetCatalog catalog) {
        this.props = placements.stream().map(placement -> instanceFor(placement, theme, catalog)).toList();
    }

    /** Draws every prop with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        for (ModelInstance prop : props) {
            batch.render(prop, environment);
        }
    }

    /** How many prop instances were built. */
    public int count() {
        return props.size();
    }

    private static ModelInstance instanceFor(PropPlacement placement, String theme, AssetCatalog catalog) {
        WorldPoint point = WorldPoint.ofGrid(placement.position());
        ModelInstance instance = new ModelInstance(catalog.model(placement.modelId(), theme));
        instance.transform.setToTranslation(point.x(), point.y(), point.z());
        instance.transform.rotate(Vector3.Y, placement.quarterTurns() * QUARTER_TURN_DEGREES);
        return instance;
    }
}
