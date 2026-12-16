package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import dev.erizo.firewall.client.assets.AssetCatalog;
import java.util.function.BooleanSupplier;

/** Shared sound preference and window controls for the title and pause screens. */
public final class GameOptions {
    private final Preferences settings = Gdx.app.getPreferences("erizo-opciones");
    private final AssetCatalog catalog;
    private boolean muted = settings.getBoolean("muted", false);
    private int width;
    private int height;

    GameOptions(AssetCatalog catalog) {
        this.catalog = catalog;
    }

    public void play(String id) {
        if (!muted) {
            Sound sound = catalog.sound(id);
            if (sound != null) {
                sound.play();
            }
        }
    }

    public void toggleFullscreen() {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(width, height);
        } else {
            width = Gdx.graphics.getWidth();
            height = Gdx.graphics.getHeight();
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }

    Table controls(UiStyles styles) {
        Table pair = new Table();
        pair.add(toggle(styles, "icon.volume", "icon.mute", () -> muted, () -> {
            muted = !muted;
            settings.putBoolean("muted", muted);
            settings.flush();
        })).size(46).padRight(8);
        pair.add(toggle(styles, "icon.expand", "icon.shrink", Gdx.graphics::isFullscreen,
                this::toggleFullscreen)).size(46);
        return pair;
    }

    private Button toggle(UiStyles styles, String normal, String alternate, BooleanSupplier condition, Runnable action) {
        Button button = new Button(styles.panel(UiStyles.DARK), styles.panel(Color.valueOf("12392f")));
        button.getStyle().over = styles.panel(Color.valueOf("3e8162"));
        button.pad(0);
        var first = new TextureRegionDrawable(catalog.icon(normal));
        var second = new TextureRegionDrawable(catalog.icon(alternate));
        Image icon = new Image(first) {
            @Override
            public void act(float delta) {
                super.act(delta);
                setDrawable(condition.getAsBoolean() ? second : first);
            }
        };
        button.add(icon).size(27);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
                play("sfx.ui.click");
            }
        });
        return button;
    }
}
