package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Optional;
import java.util.Set;

/** The see-through tower shown on the hovered tile while placing, tinted by whether it fits there. */
public final class PlacementGhost {

    private static final float OPACITY = 0.6f;

    private final AssetCatalog catalog;
    private final PlacementRule rule;
    private TowerKind kind;
    private ModelInstance instance;
    private GridPosition hovered;
    private GhostTint tint = GhostTint.INVALID;

    public PlacementGhost(AssetCatalog catalog, PlacementRule rule) {
        this.catalog = catalog;
        this.rule = rule;
    }

    /** Starts placing a tower of the given kind. */
    public void pick(TowerKind kind) {
        this.kind = kind;
        this.instance = new ModelInstance(catalog.model(UnitModelIds.towerModel(kind)));
        this.hovered = null;
    }

    /** Stops placing, hiding the ghost. */
    public void clear() {
        kind = null;
        instance = null;
        hovered = null;
    }

    /** Moves the ghost to the tile under the mouse, or hides it when the mouse is off the map. */
    public void hover(Optional<GridPosition> tile, Set<GridPosition> occupied) {
        if (instance == null || tile.isEmpty()) {
            hovered = null;
            return;
        }
        hovered = tile.get();
        tint = GhostTint.forValidity(rule.canPlaceAt(hovered, occupied));
        WorldPoint point = WorldPoint.ofGrid(hovered);
        instance.transform.setToTranslation(point.x(), point.y(), point.z());
        applyTint();
    }

    /** The tile a click would place the tower on, empty unless the hovered tile is valid. */
    public Optional<GridPosition> placeableTile() {
        return isShown() && tint == GhostTint.VALID ? Optional.of(hovered) : Optional.empty();
    }

    public Optional<TowerKind> kind() {
        return Optional.ofNullable(kind);
    }

    /** Draws the ghost model when it is over the map. */
    public void render(ModelBatch batch, Environment environment) {
        if (isShown()) {
            batch.render(instance, environment);
        }
    }

    /** Draws the ghost's range circle, plus a cross when the tile is not valid. */
    public void renderRange(RangeDecal decal, Camera camera) {
        if (!isShown()) {
            return;
        }
        WorldPoint center = WorldPoint.ofGrid(hovered);
        decal.drawRange(camera, center, kind.stats().rangeTiles(), tint.color());
        if (tint == GhostTint.INVALID) {
            decal.drawCross(camera, center, tint.color());
        }
    }

    private boolean isShown() {
        return instance != null && hovered != null;
    }

    private void applyTint() {
        for (Material material : instance.materials) {
            material.set(ColorAttribute.createDiffuse(tint.color()));
            material.set(new BlendingAttribute(OPACITY));
        }
    }
}
