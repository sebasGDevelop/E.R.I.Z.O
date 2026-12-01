package dev.erizo.firewall.client.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ImmediateModeRenderer20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;

/** Draws range circles and build spot rings on the ground, just above the tiles. */
public final class RangeDecal implements Disposable {

    private static final int SEGMENTS = 48;
    private static final int RING_SEGMENTS = 32;
    private static final int VERTICES_PER_SEGMENT = 6;
    private static final float LIFT = 0.06f;
    private static final float RING_LIFT = 0.02f;

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final ImmediateModeRenderer20 fills =
            new ImmediateModeRenderer20(RING_SEGMENTS * VERTICES_PER_SEGMENT, false, true, 0);

    /** Draws the ground circle of the given radius around the center. */
    public void drawRange(Camera camera, WorldPoint center, double radius, Color color) {
        List<WorldPoint> outline = RangeCircle.outline(center, radius, SEGMENTS);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(color);
        for (int i = 0; i < outline.size(); i++) {
            line(outline.get(i), outline.get((i + 1) % outline.size()));
        }
        shapes.end();
    }

    /** Draws a filled, see-through ring on the ground that towers in front of it still hide. */
    public void drawRing(Camera camera, WorldPoint center, double innerRadius, double outerRadius, Color color) {
        List<WorldPoint> inner = RangeCircle.outline(center, innerRadius, RING_SEGMENTS);
        List<WorldPoint> outer = RangeCircle.outline(center, outerRadius, RING_SEGMENTS);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        fills.begin(camera.combined, GL20.GL_TRIANGLES);
        for (int i = 0; i < RING_SEGMENTS; i++) {
            int next = (i + 1) % RING_SEGMENTS;
            triangle(color, inner.get(i), outer.get(i), outer.get(next));
            triangle(color, inner.get(i), outer.get(next), inner.get(next));
        }
        fills.end();
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void triangle(Color color, WorldPoint first, WorldPoint second, WorldPoint third) {
        for (WorldPoint point : List.of(first, second, third)) {
            fills.color(color);
            fills.vertex(point.x(), point.y() + RING_LIFT, point.z());
        }
    }

    private void line(WorldPoint from, WorldPoint to) {
        shapes.line(from.x(), from.y() + LIFT, from.z(), to.x(), to.y() + LIFT, to.z());
    }

    @Override
    public void dispose() {
        shapes.dispose();
        fills.dispose();
    }
}
