package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.defense.SpotMenuModel;
import dev.erizo.firewall.client.hud.HudPresenter;
import dev.erizo.firewall.client.hud.HudStage;
import dev.erizo.firewall.client.render.BountyNumbers;
import dev.erizo.firewall.client.render.DefenseScene;
import dev.erizo.firewall.client.render.GroundPicker;
import dev.erizo.firewall.client.render.RangeMarker;
import dev.erizo.firewall.client.render.TowerSelection;
import dev.erizo.firewall.client.render.effect.EffectListener;
import dev.erizo.firewall.client.render.effect.EffectQueue;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/** The match: the 3D map with its HUD, the build spot menu and the tower panel. */
public final class DefenseScreen extends ScreenAdapter {

    private static final float ZOOM_STEP = 0.1f;

    private final MapLayout map;
    private final AssetCatalog catalog;
    private final DefensePresenter presenter;
    private final Consumer<MatchResult> onFinished;
    private final DefenseScene scene;
    private final GroundPicker picker;
    private final HudStage hud;
    private final HudPresenter hudPresenter;
    private final TowerPanel towerPanel;
    private final SpotMenu spotMenu;
    private final EffectQueue effects = new EffectQueue();
    private final BountyNumbers bountyNumbers;
    private final InputMultiplexer playInput;
    private Optional<GridPosition> hovered = Optional.empty();
    private GridPosition selected;
    private boolean finished;

    public DefenseScreen(
            MapLayout map,
            AssetCatalog catalog,
            UiStyles styles,
            Function<DomainEventPublisher, DefensePresenter> startMatch,
            Consumer<MatchResult> onFinished) {
        DomainEventPublisher events = new DomainEventPublisher();
        this.map = map;
        this.catalog = catalog;
        this.presenter = startMatch.apply(events);
        this.onFinished = onFinished;
        this.scene = new DefenseScene(map, catalog);
        this.picker = new GroundPicker(map);
        this.hud = new HudStage(new ScreenViewport(), catalog);
        this.hudPresenter = new HudPresenter(hud, presenter.totalWaves());
        this.towerPanel = new TowerPanel(styles, this::upgradeSelected, this::cycleSelectedTarget, this::sellSelected);
        this.spotMenu = new SpotMenu(styles, catalog, this::placeOnSpot);
        this.bountyNumbers = new BountyNumbers(presenter.tracks()::lastKnown);
        events.register(new EffectListener(effects, presenter.tracks()::lastKnown));
        events.register(bountyNumbers);
        hud.addSidePanel(towerPanel);
        hud.stage().addActor(spotMenu);
        this.playInput = new InputMultiplexer(hud.stage(), new WorldInput());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(playInput);
    }

    @Override
    public void render(float deltaSeconds) {
        presenter.update(deltaSeconds);
        bountyNumbers.update(deltaSeconds);
        playEffects();
        refreshPanels();
        refreshSpotMenu();
        scene.render(presenter.match(), presenter.tracks(), presenter.alpha(), hovered, shownRange(),
                bountyNumbers.active());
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
            effects.poll()
                    .map(effect -> catalog.sound(effect.soundId()))
                    .ifPresent(Sound::play);
        }
    }

    private void refreshPanels() {
        hudPresenter.refresh(presenter.match(), presenter.waveNumber(), presenter.buildTicksRemaining(),
                presenter.nextWaveEnemies());
        Optional<TowerSelection> selection = selection();
        if (selection.isEmpty()) {
            selected = null;
            towerPanel.hide();
            return;
        }
        towerPanel.show(selection.get(), presenter.strategyAt(selected),
                upgrade -> presenter.canUpgrade(selected, upgrade));
    }

    private void refreshSpotMenu() {
        Optional<SpotMenuModel> model = spotMenu.spot()
                .flatMap(spot -> SpotMenuModel.forTile(map, presenter.match(), spot));
        if (model.isEmpty()) {
            spotMenu.close();
            return;
        }
        spotMenu.show(model.get(), scene.screenPositionOf(model.get().spot()));
    }

    private Optional<RangeMarker> shownRange() {
        Optional<RangeMarker> preview = spotMenu.spot().flatMap(spot -> spotMenu.hoveredOption()
                .map(kind -> new RangeMarker(spot, kind.stats().rangeTiles())));
        if (preview.isPresent()) {
            return preview;
        }
        return selection().map(tower -> new RangeMarker(tower.position(), tower.rangeTiles()));
    }

    private void finishWhenOver() {
        if (presenter.isOver() && !finished) {
            finished = true;
            onFinished.accept(presenter.result());
        }
    }

    private Optional<TowerSelection> selection() {
        return Optional.ofNullable(selected).flatMap(presenter::selectionAt);
    }

    private void placeOnSpot(TowerKind kind) {
        spotMenu.spot()
                .filter(spot -> presenter.placeTower(kind, spot))
                .ifPresent(spot -> spotMenu.close());
    }

    private void upgradeSelected(UpgradeKind upgrade) {
        if (selected != null) {
            presenter.upgrade(selected, upgrade);
        }
    }

    private void cycleSelectedTarget() {
        if (selected != null) {
            presenter.cycleStrategy(selected);
        }
    }

    private void sellSelected() {
        if (selected != null && presenter.sell(selected)) {
            selected = null;
        }
    }

    private Optional<GridPosition> tileUnder(int screenX, int screenY) {
        return picker.tileUnder(scene.camera().camera().getPickRay(screenX, screenY));
    }

    private void clickTile(Optional<GridPosition> tile) {
        spotMenu.close();
        Optional<SpotMenuModel> menu = tile.flatMap(target -> SpotMenuModel.forTile(map, presenter.match(), target));
        if (menu.isPresent()) {
            selected = null;
            spotMenu.open(menu.get());
            return;
        }
        selected = tile.filter(target -> presenter.selectionAt(target).isPresent()).orElse(null);
    }

    private void cancel() {
        spotMenu.close();
        selected = null;
    }

    /** Mouse and keyboard on the 3D map: hover, open menus, select, rotate and zoom. */
    private final class WorldInput extends InputAdapter {

        @Override
        public boolean mouseMoved(int screenX, int screenY) {
            hovered = tileUnder(screenX, screenY);
            return false;
        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (button == Input.Buttons.RIGHT) {
                cancel();
                return true;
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
            } else if (keycode == Input.Keys.ESCAPE) {
                cancel();
            }
            return true;
        }

        @Override
        public boolean scrolled(float amountX, float amountY) {
            scene.camera().zoomBy(amountY * ZOOM_STEP);
            return true;
        }
    }
}
