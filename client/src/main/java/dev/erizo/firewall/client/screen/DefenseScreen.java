package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import dev.erizo.firewall.application.PlayMissionUseCase;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.DefensePresenter;
import dev.erizo.firewall.client.hud.HudPresenter;
import dev.erizo.firewall.client.hud.HudStage;
import dev.erizo.firewall.client.mission.MissionOverlay;
import dev.erizo.firewall.client.render.BountyNumbers;
import dev.erizo.firewall.client.render.DefenseScene;
import dev.erizo.firewall.client.render.GroundPicker;
import dev.erizo.firewall.client.render.PlacementGhost;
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

/** The match: the 3D map with its HUD, the tower panel and the spy mission overlay. */
public final class DefenseScreen extends ScreenAdapter {

    private static final float ZOOM_STEP = 0.1f;

    private final AssetCatalog catalog;
    private final DefensePresenter presenter;
    private final Consumer<MatchResult> onFinished;
    private final DefenseScene scene;
    private final GroundPicker picker;
    private final PlacementGhost ghost;
    private final HudStage hud;
    private final HudPresenter hudPresenter;
    private final TowerPanel towerPanel;
    private final MissionOverlay missionOverlay;
    private final EffectQueue effects = new EffectQueue();
    private final BountyNumbers bountyNumbers;
    private final InputMultiplexer playInput;
    private GridPosition selected;
    private boolean finished;

    public DefenseScreen(
            MapLayout map,
            AssetCatalog catalog,
            UiStyles styles,
            Function<DomainEventPublisher, DefensePresenter> startMatch,
            PlayMissionUseCase playMission,
            Consumer<MatchResult> onFinished) {
        DomainEventPublisher events = new DomainEventPublisher();
        this.catalog = catalog;
        this.presenter = startMatch.apply(events);
        this.onFinished = onFinished;
        this.scene = new DefenseScene(map, catalog);
        this.picker = new GroundPicker(map);
        this.ghost = new PlacementGhost(catalog, presenter::canPlace);
        this.hud = new HudStage(new ScreenViewport(), catalog, this::pickTower);
        this.hudPresenter = new HudPresenter(hud, presenter.totalWaves());
        this.towerPanel = new TowerPanel(styles, this::upgradeSelected, this::cycleSelectedTarget, this::sellSelected);
        this.missionOverlay = new MissionOverlay(
                new ScreenViewport(), styles.overlayLook(), playMission, presenter::answerMission,
                result -> resumeAfterMission());
        this.bountyNumbers = new BountyNumbers(presenter.tracks()::lastKnown);
        events.register(new EffectListener(effects, presenter.tracks()::lastKnown));
        events.register(bountyNumbers);
        hud.addSidePanel(towerPanel);
        this.playInput = new InputMultiplexer(hud.stage(), new WorldInput());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(playInput);
    }

    @Override
    public void render(float deltaSeconds) {
        presenter.update(deltaSeconds);
        openOfferedMission();
        bountyNumbers.update(deltaSeconds);
        playEffects();
        refreshPanels();
        scene.render(presenter.match(), presenter.tracks(), presenter.alpha(), ghost, selection(),
                bountyNumbers.active());
        hud.render(deltaSeconds);
        missionOverlay.render(deltaSeconds);
        finishWhenOver();
    }

    @Override
    public void resize(int width, int height) {
        scene.resize(width, height);
        hud.stage().getViewport().update(width, height, true);
        missionOverlay.stage().getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        scene.dispose();
        hud.dispose();
        missionOverlay.dispose();
    }

    private void openOfferedMission() {
        if (presenter.isPaused() && !missionOverlay.isOpen()) {
            ghost.clear();
            presenter.pendingMission().ifPresent(missionOverlay::open);
            Gdx.input.setInputProcessor(missionOverlay.stage());
        }
    }

    private void resumeAfterMission() {
        presenter.resume();
        Gdx.input.setInputProcessor(playInput);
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

    private void finishWhenOver() {
        if (presenter.isOver() && !finished) {
            finished = true;
            onFinished.accept(presenter.result());
        }
    }

    private Optional<TowerSelection> selection() {
        return Optional.ofNullable(selected).flatMap(presenter::selectionAt);
    }

    private void pickTower(TowerKind kind) {
        selected = null;
        ghost.pick(kind);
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
        Optional<TowerKind> placing = ghost.kind();
        if (placing.isPresent()) {
            ghost.placeableTile()
                    .filter(target -> presenter.placeTower(placing.get(), target))
                    .ifPresent(target -> ghost.clear());
            return;
        }
        selected = tile.filter(target -> presenter.selectionAt(target).isPresent()).orElse(null);
    }

    private void cancel() {
        ghost.clear();
        selected = null;
    }

    /** Mouse and keyboard on the 3D map: place, select, rotate and zoom. */
    private final class WorldInput extends InputAdapter {

        @Override
        public boolean mouseMoved(int screenX, int screenY) {
            ghost.hover(tileUnder(screenX, screenY));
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
