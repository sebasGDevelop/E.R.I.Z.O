package dev.erizo.firewall.client.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;

/** Draws screen-facing health bars and floating numbers over their world positions. */
public final class WorldOverlay implements Disposable {

    private static final float BAR_WIDTH = 32f;
    private static final float BAR_HEIGHT = 4f;
    private static final float BAR_LIFT_UNITS = 0.9f;

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font;
    private final Vector3 screen = new Vector3();

    public WorldOverlay(BitmapFont font) {
        this.font = font;
    }

    /** Draws a bar above every visible health bar, its length showing the integrity left. */
    public void drawHealthBars(Camera camera, List<HealthBar> bars) {
        useScreenProjection();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (HealthBar bar : bars) {
            if (bar.isVisible()) {
                drawBar(camera, bar);
            }
        }
        shapes.end();
    }

    /** Draws every floating number at its current height and opacity. */
    public void drawNumbers(Camera camera, List<FloatingNumber> numbers) {
        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.begin();
        for (FloatingNumber number : numbers) {
            project(camera, number.position(), 0f);
            font.setColor(1f, 0.95f, 0.4f, number.opacity());
            font.draw(batch, number.text(), screen.x, screen.y);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawBar(Camera camera, HealthBar bar) {
        project(camera, bar.at(), BAR_LIFT_UNITS);
        float left = screen.x - BAR_WIDTH / 2f;
        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(left, screen.y, BAR_WIDTH, BAR_HEIGHT);
        shapes.setColor(Color.LIME);
        shapes.rect(left, screen.y, BAR_WIDTH * bar.fill(), BAR_HEIGHT);
    }

    private void project(Camera camera, WorldPoint point, float lift) {
        screen.set(point.x(), point.y() + lift, point.z());
        camera.project(screen);
    }

    private void useScreenProjection() {
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapes.updateMatrices();
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
    }
}
