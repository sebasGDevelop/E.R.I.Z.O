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

/** The match: the 3D map with its HUD and the menu on the clicked build spot. */
public final class DefenseScreen extends ScreenAdapter {

    private static final float ZOOM_STEP = 0.1f;

    private final AssetCatalog catalog;
    private final DefensePresenter presenter;
    private final Consumer<MatchResult> onFinished;
    private final DefenseScene scene;
    private final GroundPicker picker;
    private final HudStage hud;
    private final HudPresenter hudPresenter;
    private final SpotMenu spotMenu;
    private final EffectQueue effects = new EffectQueue();
    private final BountyNumbers bountyNumbers;
    private final InputMultiplexer playInput;
    private Optional<GridPosition> hovered = Optional.empty();
    private Optional<SpotMenuModel> openMenu = Optional.empty();
    private boolean finished;

    public DefenseScreen(
            MapLayout map,
            AssetCatalog catalog,
            UiStyles styles,
            Function<DomainEventPublisher, DefensePresenter> startMatch,
            Consumer<MatchResult> onFinished) {
        DomainEventPublisher events = new DomainEventPublisher();
        this.catalog = catalog;
        this.presenter = startMatch.apply(events);
        this.onFinished = onFinished;
        this.scene = new DefenseScene(map, catalog);
        this.picker = new GroundPicker(map);
        this.hud = new HudStage(new ScreenViewport(), catalog, styles);
        this.hud.onCallWave(presenter::callWave);
        this.hudPresenter = new HudPresenter(hud, presenter.totalWaves());
        this.spotMenu = new SpotMenu(styles, catalog,
                new SpotMenuActions(this::placeOnSpot, this::upgradeOnSpot, this::cycleTargetOnSpot, this::sellOnSpot));
        this.bountyNumbers = new BountyNumbers(presenter.tracks()::lastKnown);
        events.register(new EffectListener(effects, presenter.tracks()::lastKnown));
        events.register(bountyNumbers);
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
        hudPresenter.refresh(presenter.match(), presenter.waveNumber(), presenter.buildTicksRemaining(),
                presenter.nextWaveEnemies(), presenter.callOffer());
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

    private void refreshSpotMenu() {
        openMenu = spotMenu.spot().flatMap(presenter::menuAt);
        if (openMenu.isEmpty()) {
            spotMenu.close();
            return;
        }
        spotMenu.show(openMenu.get(), scene.screenPositionOf(openMenu.get().spot()));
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
        spotMenu.spot()
                .filter(spot -> presenter.placeTower(kind, spot))
                .ifPresent(spot -> closeMenu());
    }

    private void upgradeOnSpot(UpgradeKind upgrade) {
        spotMenu.spot().ifPresent(spot -> presenter.upgrade(spot, upgrade));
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
        return picker.tileUnder(scene.camera().camera().getPickRay(screenX, screenY));
    }

    private void clickTile(Optional<GridPosition> tile) {
        closeMenu();
        tile.filter(target -> presenter.menuAt(target).isPresent()).ifPresent(spotMenu::open);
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
                closeMenu();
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
