package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import dev.erizo.firewall.client.hud.DisplayNames;
import dev.erizo.firewall.client.render.TowerSelection;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.UpgradeKind;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** The panel for a selected tower: its range, upgrades, target strategy and sell value, with actions. */
public final class TowerPanel extends Table {

    private static final float PAD = 6f;
    private static final float WIDTH = 240f;
    private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.6f);

    private final Label name;
    private final Label range;
    private final Label upgrades;
    private final TextButton target;
    private final TextButton sell;
    private final Map<UpgradeKind, TextButton> upgradeButtons = new EnumMap<>(UpgradeKind.class);

    public TowerPanel(UiStyles styles, Consumer<UpgradeKind> onUpgrade, Runnable onCycleTarget, Runnable onSell) {
        this.name = styles.body("");
        this.range = styles.body("");
        this.upgrades = styles.body("");
        this.target = action(styles.button(""), onCycleTarget);
        this.sell = action(styles.button(""), onSell);
        setBackground(styles.panel(BACKGROUND));
        pad(PAD * 2);
        add(name).left().row();
        add(range).left().row();
        add(upgrades).left().padBottom(PAD).row();
        for (UpgradeKind upgrade : UpgradeKind.values()) {
            TextButton button = action(styles.button(""), () -> onUpgrade.accept(upgrade));
            upgradeButtons.put(upgrade, button);
            add(button).width(WIDTH).pad(PAD / 2f).row();
        }
        add(target).width(WIDTH).pad(PAD / 2f).row();
        add(sell).width(WIDTH).pad(PAD / 2f);
        setVisible(false);
    }

    /** Shows the tower's details, disabling the upgrades the match does not allow right now. */
    public void show(TowerSelection selection, TargetStrategyKind strategy, Predicate<UpgradeKind> allowed) {
        name.setText(DisplayNames.of(selection.kind()));
        range.setText("Range " + selection.rangeTiles() + " tiles");
        upgrades.setText("Upgrades " + selection.upgradeCount() + "/" + Tower.MAX_UPGRADES);
        upgradeButtons.forEach((upgrade, button) -> {
            button.setText(DisplayNames.of(upgrade) + "  " + upgrade.cost());
            button.setDisabled(!allowed.test(upgrade));
        });
        target.setText("Target: " + DisplayNames.of(strategy));
        sell.setText("Sell for " + selection.sellRefund());
        setVisible(true);
    }

    /** Hides the panel when no tower is selected. */
    public void hide() {
        setVisible(false);
    }

    private static TextButton action(TextButton button, Runnable onClick) {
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
}
