package dev.erizo.firewall.client.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import dev.erizo.firewall.client.defense.EnemyTracks;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import java.util.ArrayList;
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
    private final List<Burst> bursts = new ArrayList<>();

    private static final class Strike {
        final WorldPoint source;
        final WorldPoint target;
        final TowerKind kind;
        float age;

        Strike(WorldPoint source, WorldPoint target, TowerKind kind, float delay) {
            this.source = source;
            this.target = target;
            this.kind = kind;
            age = -delay;
        }
    }

    private final List<Strike> strikes = new ArrayList<>();
    private final Vector3 origin = new Vector3();

    void strike(WorldPoint source, WorldPoint target, TowerKind kind) {
        // The simulation resolves a volley in one tick. Stagger its individual shots on screen.
        int earlier = 0;
        for (Strike strike : strikes) {
            if (strike.source.equals(source)) {
                earlier++;
            }
        }
        strikes.add(new Strike(source, target, kind, earlier * 0.09f));
    }

    void drawAbilities(OrthographicCamera camera, List<Tower> towers, float time, float delta) {
        float unit = Gdx.graphics.getHeight() / (camera.viewportHeight * camera.zoom);
        useScreenProjection();
        blend();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Tower tower : towers) {
            WorldPoint at = WorldPoint.ofGrid(tower.position());
            if (tower.kind() == TowerKind.HONEYPOT) {
                drawPollen(camera, at, time, unit);
            }
            if (tower.upgradeCount() > 0) {
                project(camera, at, 0f);
                for (int i = 0; i < tower.upgradeCount(); i++) {
                    float x = screen.x + (i - (tower.upgradeCount() - 1) / 2f) * unit * 0.18f;
                    star(x, screen.y - 0.13f * unit, unit * 0.093f);
                }
            }
        }
        for (Strike strike : strikes) {
            if (strike.age >= 0) {
                drawStrike(camera, strike, unit);
            }
            strike.age += delta;
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        strikes.removeIf(strike -> strike.age >= 0.24f);
    }

    private void drawStrike(Camera camera, Strike strike, float unit) {
        boolean beam = strike.kind == TowerKind.SCANNER_LENS;
        float t = strike.age / 0.24f;
        project(camera, strike.source, beam ? 1.04f : 0.77f);
        origin.set(screen);
        project(camera, strike.target, 0.32f);
        if (beam) {
            shapes.setColor(0.07f, 0.85f, 1f, 0.46f * (1f - t));
            shapes.rectLine(origin.x, origin.y, screen.x, screen.y, unit * 0.14f);
            shapes.setColor(0.7f, 1f, 1f, 1f - t);
            shapes.rectLine(origin.x, origin.y, screen.x, screen.y, unit * 0.047f);
            shapes.circle(screen.x, screen.y, unit * 0.13f * (1f - t), 10);
        } else {
            float dx = screen.x - origin.x;
            float dy = screen.y - origin.y;
            float x = origin.x + t * dx;
            float y = origin.y + t * dy + unit * 0.32f * MathUtils.sin(MathUtils.PI * t);
            float angle = MathUtils.atan2(dy + unit * MathUtils.cos(MathUtils.PI * t), dx);
            float u = MathUtils.cos(angle) * unit;
            float v = MathUtils.sin(angle) * unit;
            shapes.setColor(0.96f, 0.33f, 0.03f, 0.75f);
            shapes.rectLine(x - u * 0.32f, y - v * 0.32f, x, y, unit * 0.085f);
            shapes.setColor(1f, 0.95f, 0.65f, 1f);
            shapes.triangle(x + u * 0.2f, y + v * 0.2f, x - v * 0.08f, y + u * 0.08f,
                    x + v * 0.08f, y - u * 0.08f);
        }
    }

    private void drawPollen(Camera camera, WorldPoint at, float time, float unit) {
        project(camera, at, 0.55f);
        for (int i = 0; i < 8; i++) {
            float phase = (time * 0.67f + i / 8f) % 1f;
            float angle = time * 2f + i * 2.4f;
            float x = screen.x + unit * (0.32f + phase * 0.39f) * MathUtils.cos(angle);
            float y = screen.y + unit * (phase * 0.58f + 0.16f * MathUtils.sin(angle));
            shapes.setColor(1f, 0.87f, 0.19f, MathUtils.sin(phase * MathUtils.PI));
            shapes.circle(x, y, unit * 0.044f, 6);
        }
    }

    private void star(float x, float y, float radius) {
        shapes.setColor(0.27f, 0.14f, 0.1f, 0.92f);
        shapes.circle(x, y, radius * 1.14f, 12);
        shapes.setColor(Color.GOLD);
        for (int i = 0; i < 5; i++) {
            float angle = i * MathUtils.PI2 / 5f;
            float u = MathUtils.sin(angle) * radius;
            float v = MathUtils.cos(angle) * radius;
            shapes.triangle(x + u, y + v, x - v * 0.38f, y + u * 0.38f, x + v * 0.38f, y - u * 0.38f);
        }
    }

    private static final class Burst {
        final WorldPoint point;
        final Color color;
        float age;

        Burst(WorldPoint point, Color color) {
            this.point = point;
            this.color = color;
        }
    }

    void burst(WorldPoint at, Color color, float lift) {
        bursts.add(new Burst(new WorldPoint(at.x(), at.y() + lift, at.z()), color));
    }

    void shadows(Camera camera, List<Tower> towers, EnemyTracks tracks, double alpha) {
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthMask(false);
        blend();
        shapes.setProjectionMatrix(camera.combined);
        shapes.identity();
        shapes.translate(0f, 0.009f, 0f);
        shapes.rotate(1f, 0f, 0f, 90f);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Tower tower : towers) {
            shadow(WorldPoint.ofGrid(tower.position()), 0.43f);
        }
        for (Enemy enemy : tracks.active()) {
            shadow(tracks.pointAt(enemy.id(), alpha), enemy.isSwarmMember() ? 0.16f : 0.31f);
        }
        shapes.end();
        shapes.identity();
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void shadow(WorldPoint point, float radius) {
        shapes.setColor(0.08f, 0.04f, 0.15f, 0.15f);
        for (int layer = 0; layer < 3; layer++) {
            shapes.circle(point.x() - 0.045f, point.z() - 0.03f, radius, 18);
            radius *= 0.77f;
        }
    }

    private static void blend() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    void drawBursts(OrthographicCamera camera, float delta) {
        if (bursts.isEmpty()) {
            return;
        }
        float unit = Gdx.graphics.getHeight() / (camera.viewportHeight * camera.zoom);
        useScreenProjection();
        blend();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Burst burst : bursts) {
            float t = burst.age;
            project(camera, burst.point, 0.55f * t);
            float radius = unit * (0.08f + 0.47f * t * (2f - t));
            float size = unit * 0.067f * (1f - t);
            Color color = burst.color;
            for (int i = 0; i < 9; i++) {
                float angle = i * MathUtils.PI2 / 9f + t;
                float x = screen.x + MathUtils.cos(angle) * radius;
                float y = screen.y + MathUtils.sin(angle) * radius * 0.76f;
                shapes.setColor(color.r, color.g, color.b, 0.28f * (1f - t));
                shapes.circle(x, y, size * 2f, 8);
                shapes.setColor(color.r, color.g, color.b, 1f - t);
                shapes.triangle(x - size, y, x, y + size * 1.6f, x + size, y);
                shapes.triangle(x - size, y, x, y - size * 1.6f, x + size, y);
            }
            burst.age += delta / 0.43f;
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        bursts.removeIf(burst -> burst.age >= 1f);
    }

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
