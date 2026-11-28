package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;

/** Draws range circles and a blocked-tile cross on the ground, just above the tiles. */
public final class RangeDecal implements Disposable {

    private static final int SEGMENTS = 48;
    private static final float LIFT = 0.06f;
    private static final float CROSS_HALF = 0.35f;

    private final ShapeRenderer shapes = new ShapeRenderer();

    /** Draws the ground circle of the given radius around the center. */
    public void drawRange(Camera camera, WorldPoint center, double radius, Color color) {
        List<WorldPoint> outline = RangeCircle.outline(center, radius, SEGMENTS);
        begin(camera, color);
        for (int i = 0; i < outline.size(); i++) {
            line(outline.get(i), outline.get((i + 1) % outline.size()));
        }
        shapes.end();
    }

    /** Draws a cross on a tile, so a blocked placement is told apart by shape as well as color. */
    public void drawCross(Camera camera, WorldPoint center, Color color) {
        begin(camera, color);
        line(offset(center, -CROSS_HALF, -CROSS_HALF), offset(center, CROSS_HALF, CROSS_HALF));
        line(offset(center, -CROSS_HALF, CROSS_HALF), offset(center, CROSS_HALF, -CROSS_HALF));
        shapes.end();
    }

    private void begin(Camera camera, Color color) {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(color);
    }

    private void line(WorldPoint from, WorldPoint to) {
        shapes.line(from.x(), from.y() + LIFT, from.z(), to.x(), to.y() + LIFT, to.z());
    }

    private WorldPoint offset(WorldPoint center, float dx, float dz) {
        return new WorldPoint(center.x() + dx, center.y(), center.z() + dz);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
