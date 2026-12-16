package dev.erizo.firewall.client.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.EnemyTracks;
import dev.erizo.firewall.client.render.effect.VisualEffect;
import dev.erizo.firewall.client.render.effect.VisualEffectKind;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerHit;
import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.TowerId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.mgsx.gltf.scene3d.lights.DirectionalLightEx;
import net.mgsx.gltf.scene3d.shaders.PBRShaderConfig;
import net.mgsx.gltf.scene3d.shaders.PBRShaderProvider;

/** Draws the 3D match from the current domain state: map, towers, enemies and ground markers. */
public final class DefenseScene implements Disposable {

    private static final Color SKY = new Color(0.55f, 0.75f, 0.85f, 1f);
    private static final Color RANGE = Color.CYAN;
    private static final Color SPOT = new Color(1f, 0.98f, 0.78f, 0.88f);
    private static final Color SPOT_HOVERED = new Color(1f, 0.85f, 0.25f, 0.95f);
    private static final float SPOT_INNER_RADIUS = 0.30f;
    private static final float SPOT_OUTER_RADIUS = 0.42f;
    private static final float SPOT_HOVERED_OUTER_RADIUS = 0.47f;
    private static final float SUN_INTENSITY = 2.7f;

    private final AssetCatalog catalog;
    private final ModelBatch batch;
    private final Environment environment = new Environment();
    private final IsoCamera camera;
    private final MapView mapView;
    private final PropView propView;
    private final BuildSpotMarkers spotMarkers;
    private final BuzzCloudView buzzCloud;
    private final RangeDecal decal = new RangeDecal();
    private final WorldOverlay overlay;
    private float time;
    private float delta;
    private final Map<TowerId, TowerView> towers = new HashMap<>();
    private final Map<EnemyId, EnemyView> enemies = new HashMap<>();

    public DefenseScene(MapLayout map, AssetCatalog catalog) {
        this(map, List.of(), "", catalog);
    }

    public DefenseScene(MapLayout map, List<PropPlacement> props, String theme, AssetCatalog catalog) {
        this.catalog = catalog;
        this.batch = new ModelBatch(PBRShaderProvider.createDefault(shaderConfig()));
        this.camera = new IsoCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), mapCenter(map));
        this.mapView = new MapView(map, catalog);
        this.propView = new PropView(props, theme, catalog);
        this.spotMarkers = new BuildSpotMarkers(map);
        this.buzzCloud = new BuzzCloudView(catalog);
        this.overlay = new WorldOverlay(catalog.font("font.body"));
        // Without an environment map the PBR shader adds ambient RGB directly to each pixel.
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.012f, 0.007f, 0.019f, 1f));
        environment.add(new DirectionalLightEx().set(new Color(1f, 0.96f, 0.84f, 1f),
                new Vector3(0.16f, -1f, -0.67f).nor(), SUN_INTENSITY));
        environment.add(new DirectionalLightEx().set(new Color(0.76f, 0.89f, 1f, 1f),
                new Vector3(-1f, -0.54f, 0.08f).nor(), 1.55f));
        environment.add(new DirectionalLightEx().set(new Color(1f, 0.9f, 0.72f, 1f),
                new Vector3(0.8f, -0.48f, 1f).nor(), 1.4f));
    }

    /** Draws one frame: the world, build spot rings, range circles, health bars and bounty numbers. */
    public void render(DefenseMatch match, EnemyTracks tracks, double alpha, Optional<GridPosition> hovered,
                       Optional<RangeMarker> range, List<FloatingNumber> numbers, float frameTime) {
        delta = Math.min(frameTime, 0.1f);
        time += delta;
        syncTowers(match.towers(), hovered);
        Gdx.gl.glClearColor(SKY.r, SKY.g, SKY.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        batch.begin(camera.camera());
        mapView.render(batch, environment);
        propView.render(batch, environment);
        towers.values().forEach(view -> view.render(batch, environment));
        drawEnemies(tracks, alpha);
        batch.end();
        overlay.shadows(camera.camera(), match.towers(), tracks, alpha);
        for (TowerView tower : towers.values()) {
            tower.drawAura(decal, camera.camera());
        }
        drawSpotMarkers(match, hovered);
        range.ifPresent(marker -> decal.drawRange(
                camera.camera(), WorldPoint.ofGrid(marker.center()), marker.rangeTiles(), RANGE));
        overlay.drawAbilities(camera.camera(), match.towers(), time, delta);
        overlay.drawBursts(camera.camera(), delta);
        overlay.drawHealthBars(camera.camera(), healthBars(tracks, alpha));
        overlay.drawNumbers(camera.camera(), numbers);
    }

    public void showNest(boolean visible) {
        mapView.showNest(visible);
    }

    public void strike(TowerHit hit, WorldPoint target) {
        overlay.strike(WorldPoint.ofGrid(hit.source()), target, hit.kind());
    }

    public void play(VisualEffect effect) {
        if (effect.kind() == VisualEffectKind.PLACE) {
            overlay.burst(effect.at(), Color.LIME, 0.12f);
        } else if (effect.kind() == VisualEffectKind.DISINFECT) {
            overlay.burst(effect.at(), Color.GOLD, 0.35f);
        }
    }

    /** Where the center of the tile appears in the window, in pixels from the bottom left. */
    public Vector2 screenPositionOf(GridPosition tile) {
        WorldPoint point = WorldPoint.ofGrid(tile);
        Vector3 screen = camera.camera().project(new Vector3(point.x(), point.y(), point.z()));
        return new Vector2(screen.x, screen.y);
    }

    public IsoCamera camera() {
        return camera;
    }

    /** Keeps the camera's view matched to the window. */
    public void resize(int width, int height) {
        camera.resize(width, height);
    }

    private void drawSpotMarkers(DefenseMatch match, Optional<GridPosition> hovered) {
        for (SpotMarker marker : spotMarkers.markers(match, hovered)) {
            decal.drawRing(camera.camera(), WorldPoint.ofGrid(marker.position()), SPOT_INNER_RADIUS,
                    marker.highlighted() ? SPOT_HOVERED_OUTER_RADIUS + 0.025 * Math.sin(time * 7) : SPOT_OUTER_RADIUS,
                    marker.highlighted() ? SPOT_HOVERED : SPOT);
        }
    }

    private void drawEnemies(EnemyTracks tracks, double alpha) {
        List<Enemy> walkers = tracks.active().stream().filter(enemy -> !enemy.isSwarmMember()).toList();
        List<Enemy> swarm = tracks.active().stream().filter(Enemy::isSwarmMember).toList();
        drawWalkers(walkers, tracks, alpha);
        drawSwarm(swarm, tracks, alpha);
    }

    private void drawWalkers(List<Enemy> walkers, EnemyTracks tracks, double alpha) {
        enemies.keySet().retainAll(walkers.stream().map(Enemy::id).collect(Collectors.toSet()));
        for (Enemy enemy : walkers) {
            EnemyView view = enemies.computeIfAbsent(enemy.id(), id -> new EnemyView(enemy.kind(), catalog));
            WorldPoint at = tracks.pointAt(enemy.id(), alpha);
            view.place(at, tracks.yawDegrees(enemy.id()));
            view.animate(enemy, at, delta, overlay);
            view.render(batch, environment);
        }
    }

    private void drawSwarm(List<Enemy> swarm, EnemyTracks tracks, double alpha) {
        buzzCloud.resize(swarm.size());
        for (int index = 0; index < swarm.size(); index++) {
            EnemyId id = swarm.get(index).id();
            buzzCloud.fly(index, tracks.pointAt(id, alpha), tracks.yawDegrees(id),
                    time * 6f + (id.hashCode() % 997) * 2.4f);
        }
        buzzCloud.render(batch, environment);
    }

    private void syncTowers(List<Tower> placed, Optional<GridPosition> hovered) {
        Set<TowerId> ids = placed.stream().map(Tower::id).collect(Collectors.toSet());
        towers.keySet().retainAll(ids);
        for (Tower tower : placed) {
            TowerView view = towers.computeIfAbsent(tower.id(), id -> new TowerView(tower, catalog));
            view.animate(delta, tower.position().equals(hovered.orElse(null)), overlay);
        }
    }

    private static List<HealthBar> healthBars(EnemyTracks tracks, double alpha) {
        return tracks.active().stream()
                .map(enemy -> HealthBar.of(enemy, tracks.pointAt(enemy.id(), alpha)))
                .toList();
    }

    private static WorldPoint mapCenter(MapLayout map) {
        return new WorldPoint((map.width() - 1) / 2f, 0f, (map.height() - 1) / 2f);
    }

    private static PBRShaderConfig shaderConfig() {
        PBRShaderConfig config = PBRShaderProvider.createDefaultConfig();
        config.numDirectionalLights = 3;
        config.numPointLights = 0;
        config.numSpotLights = 0;
        config.manualSRGB = PBRShaderConfig.SRGB.NONE;
        config.manualGammaCorrection = true;
        return config;
    }

    @Override
    public void dispose() {
        batch.dispose();
        decal.dispose();
        overlay.dispose();
    }
}
