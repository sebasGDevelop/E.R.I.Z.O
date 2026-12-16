package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.defense.SpotMenuModel;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.hud.FieldEntry;
import dev.erizo.firewall.client.hud.HudPresenter;
import dev.erizo.firewall.client.hud.HudStage;
import dev.erizo.firewall.client.render.BountyNumbers;
import dev.erizo.firewall.client.render.DefenseScene;
import dev.erizo.firewall.client.render.GroundPicker;
import dev.erizo.firewall.client.render.RangeMarker;
import dev.erizo.firewall.client.render.effect.EffectListener;
import dev.erizo.firewall.client.render.effect.EffectQueue;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.DomainEventListener;
import dev.erizo.firewall.defense.TowerHit;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/** The match: the 3D map with its HUD and the menu on the clicked build spot. */
public final class DefenseScreen extends ScreenAdapter {

    private static final float ZOOM_STEP = 0.1f;

    private final DefensePresenter presenter;
    private final Consumer<MatchResult> onFinished;
    private final DefenseScene scene;
    private final GroundPicker picker;
    private final HudStage hud;
    private final HudPresenter hudPresenter;
    private final SpotMenu spotMenu;
    private final FirstPlanting lesson;
    private final EffectQueue effects = new EffectQueue();
    private final BountyNumbers bountyNumbers;
    private final InputMultiplexer playInput;
    private Optional<GridPosition> hovered = Optional.empty();
    private Optional<SpotMenuModel> openMenu = Optional.empty();
    private final CollectionProgress progress;
    private final UiStyles styles;
    private final ScreenFlow flow;
    private final String level;
    private boolean paused;
    private boolean finished;

    public DefenseScreen(
            MapLayout map,
            AssetCatalog catalog,
            UiStyles styles,
            CollectionProgress progress,
            ScreenFlow flow,
            String level,
            Function<DomainEventPublisher, DefensePresenter> startMatch,
            Consumer<MatchResult> onFinished) {
        DomainEventPublisher events = new DomainEventPublisher();
        this.flow = flow;
        this.styles = styles;
        this.level = level;
        this.progress = progress;
        this.presenter = startMatch.apply(events);
        this.onFinished = onFinished;
        this.scene = new DefenseScene(map, catalog);
        this.picker = new GroundPicker(map);
        this.hud = new HudStage(new ExtendViewport(1152, 648), catalog, styles);
        this.hudPresenter = new HudPresenter(hud, presenter.totalWaves());
        this.spotMenu = new SpotMenu(styles, catalog, progress,
                new SpotMenuActions(this::placeOnSpot, this::upgradeOnSpot, this::cycleTargetOnSpot, this::sellOnSpot));
        this.bountyNumbers = new BountyNumbers(presenter.tracks()::lastKnown);
        events.register(new EffectListener(effects, presenter.tracks()::lastKnown));
        events.register(bountyNumbers);
        events.register(new DomainEventListener() {
            @Override
            public void onTowerHit(TowerHit hit) {
                scene.strike(hit, presenter.tracks().pathPoint(hit.targetProgress()));
            }
        });
        hud.stage().addActor(spotMenu);
        this.lesson = new FirstPlanting(styles, hud, progress, map, presenter.match());
        hud.onCallWave(() -> {
            if (presenter.callWave()) {
                lesson.finish();
            }
        });
        this.playInput = new InputMultiplexer(hud.stage(), new WorldInput());
        hud.onGuide(() -> showDialog(new FieldGuide(styles, progress, this::resumeGame)));
        hud.onPause(this::openPause);
    }

    private void openPause() {
        if (!paused && !finished) {
            showDialog(new PauseMenu(styles, flow, level, this::resumeGame));
        }
    }

    private void showDialog(com.badlogic.gdx.scenes.scene2d.Actor dialog) {
        closeMenu();
        paused = true;
        hovered = Optional.empty();
        hud.stage().cancelTouchFocus();
        hud.stage().addActor(dialog);
        hud.stage().setKeyboardFocus(dialog);
        Gdx.input.setInputProcessor(hud.stage());
    }

    private void resumeGame() {
        paused = false;
        Gdx.input.setInputProcessor(playInput);
    }

    @Override
    public void pause() {
        openPause();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(playInput);
    }

    @Override
    public void render(float deltaSeconds) {
        if (!paused) {
            int before = presenter.tick();
            if (lesson.active()) {
                presenter.applyPendingCommand();
            } else {
                presenter.update(deltaSeconds);
            }
            if (before != presenter.tick()) {
                progress.observe(presenter.match());
            }
            hud.announce(progress);
            bountyNumbers.update(deltaSeconds);
        }
        playEffects();
        var preview = presenter.nextWaveEnemies();
        hudPresenter.refresh(presenter.match(), presenter.waveNumber(), presenter.buildTicksRemaining(),
                preview, presenter.callOffer());
        scene.showNest(preview.contains(EnemyKind.BUZZ_CLOUD_MEMBER)
                || presenter.tracks().active().stream().anyMatch(enemy -> enemy.isSwarmMember()));
        refreshSpotMenu();
        lesson.refresh(presenter.match(), spotMenu, scene, paused ? 0 : deltaSeconds);
        scene.render(presenter.match(), presenter.tracks(), presenter.alpha(), hovered, shownRange(),
                bountyNumbers.active(), paused ? 0 : deltaSeconds);
        hud.render(deltaSeconds);
        finishWhenOver();
    }

    @Override
    public void resize(int width, int height) {
        scene.resize(width, height);
        hud.stage().getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        scene.dispose();
        hud.dispose();
    }

    private void playEffects() {
        while (!effects.isEmpty()) {
            effects.poll().ifPresent(effect -> {
                scene.play(effect);
                styles.options().play(effect.soundId());
            });
        }
    }

    private void refreshSpotMenu() {
        openMenu = spotMenu.spot().flatMap(presenter::menuAt);
        if (openMenu.isEmpty()) {
            spotMenu.close();
            return;
        }
        spotMenu.show(openMenu.get(), scene.screenPositionOf(openMenu.get().spot()), lesson.active());
    }

    private Optional<RangeMarker> shownRange() {
        return openMenu.flatMap(menu -> menu.builtTower()
                .map(tower -> new RangeMarker(menu.spot(), tower.rangeTiles()))
                .or(() -> spotMenu.hoveredOption()
                        .map(kind -> new RangeMarker(menu.spot(), kind.stats().rangeTiles()))));
    }

    private void finishWhenOver() {
        if (presenter.isOver() && !finished) {
            finished = true;
            onFinished.accept(presenter.result());
        }
    }

    private void placeOnSpot(TowerKind kind) {
        if (!progress.has(FieldEntry.of(kind))) {
            return;
        }
        spotMenu.spot()
                .filter(spot -> presenter.placeTower(kind, spot))
                .ifPresent(spot -> closeMenu());
    }

    private void upgradeOnSpot(UpgradeKind upgrade) {
        if (upgrade == UpgradeKind.EXTENDED_RANGE || progress.has(FieldEntry.SHOT)) {
            if (spotMenu.spot().filter(spot -> presenter.upgrade(spot, upgrade)).isPresent()) {
                styles.options().play("sfx.tower.upgrade");
                if (lesson.active()) {
                    closeMenu();
                }
            }
        }
    }

    private void cycleTargetOnSpot() {
        spotMenu.spot().ifPresent(presenter::cycleStrategy);
    }

    private void sellOnSpot() {
        spotMenu.spot()
                .filter(presenter::sell)
                .ifPresent(spot -> closeMenu());
    }

    private Optional<GridPosition> tileUnder(int screenX, int screenY) {
        // The head of a 3D plant can project onto the tile behind it.
        var camera = scene.camera().camera();
        float scale = Gdx.graphics.getHeight() / (camera.viewportHeight * camera.zoom);
        for (var tower : presenter.match().towers()) {
            var base = scene.screenPositionOf(tower.position());
            float dx = (screenX - base.x) / scale;
            float dy = (screenY - Gdx.graphics.getHeight() + base.y) / scale + 0.34f;
            if (dx * dx + dy * dy < 0.36f * 0.36f) {
                return Optional.of(tower.position());
            }
        }
        return picker.tileUnder(scene.camera().camera().getPickRay(screenX, screenY));
    }

    private void clickTile(Optional<GridPosition> tile) {
        closeMenu();
        tile.filter(target -> lesson.accepts(target, presenter.match()))
                .filter(target -> presenter.menuAt(target).isPresent()).ifPresent(spotMenu::open);
    }

    private void closeMenu() {
        spotMenu.close();
        openMenu = Optional.empty();
    }

    /** Mouse and keyboard on the 3D map: hover, open menus, rotate and zoom. */
    private final class WorldInput extends InputAdapter {

        @Override
        public boolean mouseMoved(int screenX, int screenY) {
            hovered = tileUnder(screenX, screenY);
            return false;
        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (button == Input.Buttons.RIGHT) {
                closeMenu();
                return true;
            }
            if (button != Input.Buttons.LEFT) {
                return false;
            }
            clickTile(tileUnder(screenX, screenY));
            return true;
        }

        @Override
        public boolean keyDown(int keycode) {
            if (keycode == Input.Keys.Q) {
                scene.camera().rotateCounterclockwise();
            } else if (keycode == Input.Keys.E) {
                scene.camera().rotateClockwise();
            } else if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.P) {
                openPause();
                return true;
            }
            hovered = tileUnder(Gdx.input.getX(), Gdx.input.getY());
            return true;
        }

        @Override
        public boolean scrolled(float amountX, float amountY) {
            scene.camera().zoomBy(amountY * ZOOM_STEP);
            hovered = tileUnder(Gdx.input.getX(), Gdx.input.getY());
            return true;
        }
    }
}
