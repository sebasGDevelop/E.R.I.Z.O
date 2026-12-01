package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ImageTextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.BuiltTowerMenu;
import dev.erizo.firewall.client.defense.SpotMenuModel;
import dev.erizo.firewall.client.defense.SpotOption;
import dev.erizo.firewall.client.defense.UpgradeOption;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * The menu next to a clicked build spot: tower options on a free spot, or upgrades, target strategy and
 * sell on a built tower. Disabled options cannot be picked; reports hover and picks.
 */
public final class SpotMenu extends Table {

    private static final float PAD = 6f;
    private static final float ICON_SIZE = 32f;
    private static final float BUTTON_WIDTH = 240f;
    private static final float SPOT_GAP = 28f;
    private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.7f);

    private final Map<TowerKind, ImageTextButton> towerButtons = new EnumMap<>(TowerKind.class);
    private final Map<UpgradeKind, ImageTextButton> upgradeButtons = new EnumMap<>(UpgradeKind.class);
    private final Label title;
    private final ImageTextButton target;
    private final ImageTextButton sell;
    private GridPosition spot;
    private Boolean showingTower;

    public SpotMenu(UiStyles styles, AssetCatalog catalog, SpotMenuActions actions) {
        setBackground(styles.panel(BACKGROUND));
        pad(PAD);
        setTouchable(Touchable.enabled);
        this.title = styles.body("");
        for (TowerKind kind : TowerKind.values()) {
            towerButtons.put(kind, option(styles, catalog, IconIds.towerIcon(kind), () -> actions.onPick().accept(kind)));
        }
        for (UpgradeKind upgrade : UpgradeKind.values()) {
            upgradeButtons.put(upgrade, option(styles, catalog, IconIds.upgradeIcon(upgrade),
                    () -> actions.onUpgrade().accept(upgrade)));
        }
        this.target = option(styles, catalog, IconIds.TARGET, actions.onCycleTarget());
        this.sell = option(styles, catalog, IconIds.SELL, actions.onSell());
        addListener(new KeepLeftClicksInside());
        setVisible(false);
    }

    /** Opens the menu on a spot; it shows nothing until the first {@link #show} call places it. */
    public void open(GridPosition openedSpot) {
        spot = openedSpot;
        showingTower = null;
        setVisible(false);
    }

    /** Refreshes the options and places the menu beside the spot's position in the window. */
    public void show(SpotMenuModel model, Vector2 spotOnScreen) {
        model.builtTower().ifPresentOrElse(this::showTower, () -> showTowerOptions(model));
        pack();
        placeBeside(spotOnScreen);
        setVisible(true);
    }

    /** Closes the menu without picking anything. */
    public void close() {
        spot = null;
        showingTower = null;
        setVisible(false);
    }

    /** The spot the menu is open on, empty when closed. */
    public Optional<GridPosition> spot() {
        return Optional.ofNullable(spot);
    }

    /** The tower whose build option is under the pointer, locked or not. */
    public Optional<TowerKind> hoveredOption() {
        if (spot == null || !Boolean.FALSE.equals(showingTower)) {
            return Optional.empty();
        }
        return towerButtons.entrySet().stream()
                .filter(entry -> entry.getValue().isOver())
                .map(Map.Entry::getKey)
                .findFirst();
    }

    private void showTowerOptions(SpotMenuModel model) {
        rebuildFor(false);
        for (SpotOption option : model.towerOptions()) {
            ImageTextButton button = towerButtons.get(option.kind());
            button.setText(option.label());
            button.setDisabled(!option.affordable());
        }
    }

    private void showTower(BuiltTowerMenu tower) {
        rebuildFor(true);
        title.setText(tower.title());
        for (UpgradeOption upgrade : tower.upgrades()) {
            ImageTextButton button = upgradeButtons.get(upgrade.kind());
            button.setText(upgrade.label());
            button.setDisabled(!upgrade.allowed());
        }
        target.setText(tower.targetLabel());
        sell.setText(tower.sellLabel());
    }

    private void rebuildFor(boolean tower) {
        if (Boolean.valueOf(tower).equals(showingTower)) {
            return;
        }
        showingTower = tower;
        clearChildren();
        if (tower) {
            add(title).left().pad(PAD / 2f, PAD, PAD, PAD).row();
            upgradeButtons.values().forEach(this::addRow);
            addRow(target);
            addRow(sell);
        } else {
            towerButtons.values().forEach(this::addRow);
        }
    }

    private void addRow(ImageTextButton button) {
        add(button).width(BUTTON_WIDTH).pad(PAD / 2f).row();
    }

    private void placeBeside(Vector2 spotOnScreen) {
        float maxX = Math.max(0f, getStage().getWidth() - getWidth());
        float maxY = Math.max(0f, getStage().getHeight() - getHeight());
        float x = spotOnScreen.x + SPOT_GAP;
        if (x > maxX) {
            x = spotOnScreen.x - SPOT_GAP - getWidth();
        }
        setPosition(MathUtils.clamp(x, 0f, maxX), MathUtils.clamp(spotOnScreen.y - getHeight() / 2f, 0f, maxY));
    }

    private static ImageTextButton option(UiStyles styles, AssetCatalog catalog, String iconId, Runnable onClick) {
        ImageTextButton button = styles.iconButton("", catalog.icon(iconId));
        button.getImageCell().size(ICON_SIZE).padRight(PAD);
        button.left().pad(PAD / 2f, PAD, PAD / 2f, PAD);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!button.isDisabled()) {
                    onClick.run();
                }
            }
        });
        return button;
    }

    /** Stops a left click on the menu from reaching the map; right clicks pass through and close it. */
    private static final class KeepLeftClicksInside extends InputListener {

        @Override
        public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            return button == Input.Buttons.LEFT;
        }
    }
}
