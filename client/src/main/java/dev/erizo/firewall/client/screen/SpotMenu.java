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
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.defense.SpotMenuModel;
import dev.erizo.firewall.client.defense.SpotOption;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** The menu next to a free build spot: one button per tower, locked ones disabled; reports hover and picks. */
public final class SpotMenu extends Table {

    private static final float PAD = 6f;
    private static final float ICON_SIZE = 32f;
    private static final float BUTTON_WIDTH = 240f;
    private static final float SPOT_GAP = 28f;
    private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.7f);

    private final Map<TowerKind, ImageTextButton> buttons = new EnumMap<>(TowerKind.class);
    private GridPosition spot;

    public SpotMenu(UiStyles styles, AssetCatalog catalog, Consumer<TowerKind> onPick) {
        setBackground(styles.panel(BACKGROUND));
        pad(PAD);
        setTouchable(Touchable.enabled);
        for (TowerKind kind : TowerKind.values()) {
            ImageTextButton button = styles.iconButton("", catalog.icon(IconIds.towerIcon(kind)));
            button.getImageCell().size(ICON_SIZE).padRight(PAD);
            button.left().pad(PAD / 2f, PAD, PAD / 2f, PAD);
            button.addListener(pickListener(button, kind, onPick));
            buttons.put(kind, button);
            add(button).width(BUTTON_WIDTH).pad(PAD / 2f).row();
        }
        addListener(new KeepLeftClicksInside());
        setVisible(false);
    }

    /** Opens the menu on a spot; it shows nothing until the first {@link #show} call places it. */
    public void open(SpotMenuModel model) {
        spot = model.spot();
        setVisible(false);
    }

    /** Refreshes the options and places the menu beside the spot's position in the window. */
    public void show(SpotMenuModel model, Vector2 spotOnScreen) {
        for (SpotOption option : model.towerOptions()) {
            ImageTextButton button = buttons.get(option.kind());
            button.setText(option.label());
            button.setDisabled(!option.affordable());
        }
        pack();
        placeBeside(spotOnScreen);
        setVisible(true);
    }

    /** Closes the menu without picking anything. */
    public void close() {
        spot = null;
        setVisible(false);
    }

    /** The spot the menu is open on, empty when closed. */
    public Optional<GridPosition> spot() {
        return Optional.ofNullable(spot);
    }

    /** The tower whose option is under the pointer, locked or not. */
    public Optional<TowerKind> hoveredOption() {
        if (spot == null) {
            return Optional.empty();
        }
        return buttons.entrySet().stream()
                .filter(entry -> entry.getValue().isOver())
                .map(Map.Entry::getKey)
                .findFirst();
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

    private static ChangeListener pickListener(ImageTextButton button, TowerKind kind, Consumer<TowerKind> onPick) {
        return new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!button.isDisabled()) {
                    onPick.accept(kind);
                }
            }
        };
    }

    /** Stops a left click on the menu from reaching the map; right clicks pass through and close it. */
    private static final class KeepLeftClicksInside extends InputListener {

        @Override
        public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            return button == Input.Buttons.LEFT;
        }
    }
}
