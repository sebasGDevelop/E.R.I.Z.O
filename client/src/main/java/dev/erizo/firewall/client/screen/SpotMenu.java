package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.BuiltTowerMenu;
import dev.erizo.firewall.client.defense.SpotMenuModel;
import dev.erizo.firewall.client.defense.SpotOption;
import dev.erizo.firewall.client.defense.UpgradeOption;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.hud.FieldEntry;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Contextual two-column palette. The notebook holds the explanations. */
public final class SpotMenu extends Table {

    private static final float GAP = 38f;
    private static final Color GOLD = Color.valueOf("ffda71");
    private static final Color MUTED = Color.valueOf("a7bcb7");
    private static final Color INACTIVE = Color.valueOf("334d50");
    private final Map<TowerKind, Choice> towerButtons = new EnumMap<>(TowerKind.class);
    private final Map<UpgradeKind, Choice> upgradeButtons = new EnumMap<>(UpgradeKind.class);
    private final CollectionProgress progress;
    private final Choice target;
    private final Choice sell;
    private final Label slots;
    private GridPosition spot;
    private Boolean showingTower;
    private boolean teaching;

    public SpotMenu(UiStyles styles, AssetCatalog catalog, CollectionProgress progress, SpotMenuActions actions) {
        this.progress = progress;
        setBackground(styles.panel(UiStyles.DARK));
        pad(6);
        setTouchable(Touchable.enabled);
        slots = styles.accent("");
        slots.setFontScale(0.8f);
        for (TowerKind kind : TowerKind.values()) {
            towerButtons.put(kind, new Choice(styles, catalog, IconIds.towerIcon(kind),
                    () -> actions.onPick().accept(kind)));
        }
        for (UpgradeKind upgrade : UpgradeKind.values()) {
            upgradeButtons.put(upgrade, new Choice(styles, catalog, IconIds.upgradeIcon(upgrade),
                    () -> actions.onUpgrade().accept(upgrade)));
        }
        target = new Choice(styles, catalog, IconIds.TARGET, actions.onCycleTarget());
        sell = new Choice(styles, catalog, IconIds.SELL, actions.onSell());
        sell.getStyle().up = styles.panel(Color.valueOf("894842"));
        sell.getStyle().over = styles.panel(Color.valueOf("ae5845"));
        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return button == Input.Buttons.LEFT;
            }
        });
        setVisible(false);
    }

    public void open(GridPosition openedSpot) {
        spot = openedSpot;
        showingTower = null;
        setVisible(false);
    }

    public void show(SpotMenuModel model, Vector2 spotOnScreen, boolean teaching) {
        this.teaching = teaching;
        model.builtTower().ifPresentOrElse(this::showTower, () -> showTowerOptions(model));
        pack();
        getStage().getViewport().unproject(spotOnScreen.set(spotOnScreen.x,
                Gdx.graphics.getHeight() - spotOnScreen.y));
        float maxX = Math.max(0f, getStage().getWidth() - getWidth());
        float x = spotOnScreen.x + GAP;
        if (x > maxX) {
            x = spotOnScreen.x - GAP - getWidth();
        }
        float bottom = teaching ? 112f : 12f;
        float top = getStage().getHeight() - getHeight() - 78f;
        setPosition(MathUtils.clamp(x, 0, maxX), MathUtils.clamp(spotOnScreen.y - getHeight() / 2, bottom, top));
        setVisible(true);
    }

    public void close() {
        spot = null;
        showingTower = null;
        setVisible(false);
    }

    public Optional<GridPosition> spot() {
        return Optional.ofNullable(spot);
    }

    public Actor lessonChoice() {
        return Boolean.TRUE.equals(showingTower) ? upgradeButtons.get(UpgradeKind.EXTENDED_RANGE)
                : towerButtons.get(TowerKind.SPIKE_WALL);
    }

    public Optional<TowerKind> hoveredOption() {
        if (spot == null || !Boolean.FALSE.equals(showingTower)) {
            return Optional.empty();
        }
        return towerButtons.entrySet().stream()
                .filter(entry -> entry.getValue().isOver() && progress.has(FieldEntry.of(entry.getKey())))
                .map(Map.Entry::getKey).findFirst();
    }

    private void showTowerOptions(SpotMenuModel model) {
        if (!Boolean.FALSE.equals(showingTower)) {
            showingTower = false;
            clearChildren();
            pair(towerButtons.get(TowerKind.SPIKE_WALL), towerButtons.get(TowerKind.HONEYPOT));
            pair(towerButtons.get(TowerKind.SCANNER_LENS), towerButtons.get(TowerKind.TRAFFIC_VALVE));
        }
        for (SpotOption option : model.towerOptions()) {
            boolean enabled = option.affordable() && (!teaching || option.kind() == TowerKind.SPIKE_WALL);
            towerButtons.get(option.kind()).price(FieldEntry.of(option.kind()), option.cost(), enabled);
        }
    }

    private void showTower(BuiltTowerMenu tower) {
        boolean attacks = tower.kind() == TowerKind.SPIKE_WALL || tower.kind() == TowerKind.SCANNER_LENS;
        if (!Boolean.TRUE.equals(showingTower)) {
            showingTower = true;
            clearChildren();
            add(slots).colspan(2).padBottom(2).row();
            if (attacks) {
                pair(upgradeButtons.get(UpgradeKind.EXTENDED_RANGE), upgradeButtons.get(UpgradeKind.DOUBLE_SHOT));
                pair(target, sell);
            } else {
                pair(upgradeButtons.get(UpgradeKind.EXTENDED_RANGE), sell);
            }
        }
        slots.setText(tower.upgradeCount() + " / " + Tower.MAX_UPGRADES);
        for (UpgradeOption upgrade : tower.upgrades()) {
            boolean range = upgrade.kind() == UpgradeKind.EXTENDED_RANGE;
            Choice button = upgradeButtons.get(upgrade.kind());
            button.price(range ? FieldEntry.RANGE : FieldEntry.SHOT, upgrade.cost(), upgrade.allowed() && (!teaching || range));
        }
        target.setDisabled(teaching);
        sell.setDisabled(teaching);
        target.caption.setText(switch (tower.strategy()) {
            case FIRST -> "Primero";
            case CLOSEST -> "Cerca";
            case STRONGEST -> "Fuerte";
        });
        sell.caption.setText(sell.isOver() && !teaching ? "Vender" : "+" + tower.sellValue());
    }

    private void pair(Choice left, Choice right) {
        add(left).size(84, 90).pad(2);
        add(right).size(84, 90).pad(2).row();
    }

    private final class Choice extends Button {
        private final Table footer = new Table();
        private final Image portrait;
        private final Label caption;
        private final Image coin;
        private final Image lock;
        private final Drawable original;
        private final Drawable locked;

        Choice(UiStyles styles, AssetCatalog catalog, String id, Runnable action) {
            super(styles.panel(Color.valueOf("286659")), styles.panel(Color.valueOf("19463b")));
            getStyle().over = styles.panel(Color.valueOf("429373"));
            getStyle().disabled = styles.panel(INACTIVE);
            getStyle().pressedOffsetY = -2;
            portrait = styles.image(id);
            original = portrait.getDrawable();
            boolean canLock = id.equals(FieldEntry.CUBIO.icon) || id.equals(FieldEntry.CHUGUA.icon)
                    || id.equals(FieldEntry.SHOT.icon);
            locked = canLock ? new TextureRegionDrawable(catalog.icon(id + ".locked")) : original;
            caption = styles.accent("");
            caption.setFontScale(0.81f);
            coin = styles.image(IconIds.BITS);
            lock = styles.lockIcon();
            footer.add(caption);
            pad(3, 2, 6, 2);
            add(portrait).size(58).row();
            add(footer).height(21);
            addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (!isDisabled()) {
                        action.run();
                    }
                }
            });
        }

        void price(FieldEntry entry, int value, boolean enabled) {
            boolean unlocked = progress.has(entry);
            setDisabled(!unlocked || !enabled);
            if (unlocked && coin.getParent() == null) {
                footer.clearChildren();
                footer.add(coin).size(18).padRight(3);
                footer.add(caption);
                portrait.setDrawable(original);
            } else if (!unlocked && lock.getParent() == null) {
                footer.clearChildren();
                footer.add(lock).size(20);
                portrait.setDrawable(locked);
            }
            caption.setText(unlocked ? String.valueOf(value) : "");
            caption.setColor(enabled ? GOLD : MUTED);
            portrait.setColor(unlocked && !enabled ? Color.LIGHT_GRAY : Color.WHITE);
        }
    }
}
