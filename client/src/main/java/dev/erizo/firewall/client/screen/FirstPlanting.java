package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.hud.FieldEntry;
import dev.erizo.firewall.client.hud.HudStage;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.client.render.BuildSpotMarkers;
import dev.erizo.firewall.client.render.DefenseScene;
import dev.erizo.firewall.client.render.SpotMarker;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Comparator;
import java.util.Optional;

/** One action at a time. Every step is derived from the real board, including a closed menu. */
final class FirstPlanting {
    private enum Step {
        SPOT(IconIds.NODE_INTEGRITY, "Protege el núcleo azul", "Haz clic en un círculo para defender el camino."),
        PLANT(FieldEntry.CRIOLLA.icon, "Siembra la papa criolla", "Elige la papa con espinas. Cuesta 40 bits."),
        SELECT(FieldEntry.CRIOLLA.icon, "Prepara tu defensa", "Haz clic en la papa que acabas de sembrar."),
        RANGE(FieldEntry.RANGE.icon, "Amplía su alcance", "Elige la mira con el signo + para cubrir más camino."),
        WAVE(IconIds.WAVE, "Llama la primera oleada", "Pulsa Adelantar. Tu papa ataca sola y gana bits.");

        final String icon;
        final String title;
        final String instruction;

        Step(String icon, String title, String instruction) {
            this.icon = icon;
            this.title = title;
            this.instruction = instruction;
        }
    }

    private final CollectionProgress progress;
    private final HudStage hud;
    private final UiStyles styles;
    private final Table banner = new Table();
    private final Image pointer;
    private final TextButton skip;
    private final GridPosition suggested;
    private final Vector2 point = new Vector2();
    private Step step;
    private float elapsed;

    FirstPlanting(UiStyles styles, HudStage hud, CollectionProgress progress, MapLayout map, DefenseMatch match) {
        this.progress = progress;
        this.hud = hud;
        this.styles = styles;
        pointer = styles.pointer();
        pointer.setSize(36, 36);
        pointer.setOrigin(18, 18);
        pointer.setTouchable(Touchable.disabled);
        skip = styles.button("Saltar");
        skip.getLabel().setFontScale(0.86f);
        skip.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                finish();
            }
        });
        suggested = new BuildSpotMarkers(map).markers(match, Optional.empty()).stream()
                .map(SpotMarker::position)
                .max(Comparator.comparingDouble(tile -> openingScore(map, tile))).orElse(null);
        if (progress.tutorialPending() && suggested != null && match.bits().canAfford(
                TowerKind.SPIKE_WALL.cost() + UpgradeKind.EXTENDED_RANGE.cost())) {
            banner.setBackground(styles.panel(UiStyles.DARK));
            banner.setPosition(14, 14);
            banner.setTouchable(Touchable.enabled);
            hud.stage().addActor(banner);
            hud.stage().addActor(pointer);
            show(Step.SPOT);
        }
    }

    // Favor an early bend so the player sees an attack as soon as the first wave arrives.
    private static double openingScore(MapLayout map, GridPosition tile) {
        int covered = 0;
        double distanceToSpawn = 0;
        for (int x = 0; x < map.width(); x++) {
            for (int y = 0; y < map.height(); y++) {
                GridPosition other = new GridPosition(x, y);
                if (map.tileAt(other) == TileType.SPAWN) {
                    distanceToSpawn = tile.distanceTo(other);
                }
                if (tile.distanceTo(other) <= TowerKind.SPIKE_WALL.stats().rangeTiles()
                        && (map.tileAt(other) == TileType.PATH || map.tileAt(other) == TileType.SPAWN)) {
                    covered++;
                }
            }
        }
        return covered - 1.5 * distanceToSpawn;
    }

    boolean active() {
        return step != null;
    }

    boolean accepts(GridPosition tile, DefenseMatch match) {
        return !active() || (step != Step.WAVE && (match.towers().isEmpty() || match.towerAt(tile).isPresent()));
    }

    void finish() {
        if (active()) {
            step = null;
            progress.setTutorialSeen(true);
            hud.tutorial(false, false);
            pointer.remove();
            banner.remove();
        }
    }

    void refresh(DefenseMatch match, SpotMenu menu, DefenseScene scene, float delta) {
        if (!active()) {
            return;
        }
        var towers = match.towers();
        boolean planted = !towers.isEmpty();
        if (planted && towers.getFirst().upgradeCount() > 0) {
            show(Step.WAVE);
            pointTo(hud.waveButton(), true);
        } else if (menu.isVisible()) {
            show(planted ? Step.RANGE : Step.PLANT);
            pointTo(menu.lessonChoice(), false);
        } else {
            show(planted ? Step.SELECT : Step.SPOT);
            point.set(scene.screenPositionOf(planted ? towers.getFirst().position() : suggested));
            point.y = Gdx.graphics.getHeight() - point.y;
            hud.stage().getViewport().unproject(point);
            float scale = hud.stage().getHeight() / (scene.camera().camera().viewportHeight * scene.camera().camera().zoom);
            point.y += (planted ? 0.86f : 0.22f) * scale;
        }
        elapsed += delta;
        float bob = 5f * (float) Math.sin(5f * elapsed);
        boolean below = step == Step.WAVE || point.y > hud.stage().getHeight() - 48;
        if (below && step != Step.WAVE) {
            point.y -= 86;
        }
        pointer.setRotation(below ? 180 : 0);
        pointer.setPosition(point.x - 18, point.y + (below ? -42 - bob : 6 + bob));
    }

    private void pointTo(Actor target, boolean below) {
        target.localToStageCoordinates(point.set(target.getWidth() / 2f, below ? 0 : target.getHeight()));
    }

    private void show(Step next) {
        if (step == next) {
            return;
        }
        step = next;
        hud.tutorial(true, step == Step.WAVE);
        banner.clearChildren();
        banner.pad(9, 12, 12, 12);
        banner.add(styles.image(step.icon)).size(54).padRight(12);
        Table text = new Table();
        Label title = styles.accent((step.ordinal() + 1) + "/5    " + step.title);
        title.setColor(Color.valueOf("ffce60"));
        text.add(title).left().padBottom(3).row();
        Label instruction = styles.body(step.instruction);
        instruction.setFontScale(0.88f);
        text.add(instruction).left();
        banner.add(text).padRight(20);
        banner.add(skip).size(88, 41);
        banner.pack();
    }
}
