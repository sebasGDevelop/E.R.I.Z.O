package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

/** Pausing never submits a match. Only explicit confirmation discards the current board. */
final class PauseMenu extends Table {
    private final UiStyles styles;
    private final ScreenFlow flow;
    private final String level;
    private final Runnable resume;
    private final Table panel = new Table();
    private boolean confirming;

    PauseMenu(UiStyles styles, ScreenFlow flow, String level, Runnable resume) {
        this.styles = styles;
        this.flow = flow;
        this.level = level;
        this.resume = resume;
        setFillParent(true);
        setTouchable(Touchable.enabled);
        setBackground(styles.panel(Color.valueOf("061f27b0")));
        panel.setBackground(styles.panel(UiStyles.DARK));
        panel.pad(26, 36, 30, 36);
        add(panel);
        addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int code) {
                if (code == Input.Keys.ESCAPE || code == Input.Keys.P) {
                    if (confirming) {
                        options();
                    } else {
                        close();
                    }
                }
                return true;
            }
        });
        options();
    }

    private void options() {
        confirming = false;
        panel.clearChildren();
        Table title = new Table();
        title.add(styles.image("icon.criolla")).size(54).padRight(12);
        title.add(styles.title("Pausa"));
        panel.add(title).row();
        panel.add(styles.muted(level)).padTop(5).padBottom(19).row();
        addButton("Continuar", true, this::close);
        addButton("Reiniciar nivel", false, () -> confirm("¿Reiniciar el nivel?", "Reiniciar", flow::replay));
        addButton("Mapa de campaña", false, () -> confirm("¿Volver al mapa?", "Ir al mapa", flow::openCampaign));
        addButton("Menú principal", false, () -> confirm("¿Volver al inicio?", "Ir al inicio", flow::returnToHeadquarters));
        addButton("Salir del juego", false, () -> confirm("¿Cerrar el juego?", "Salir", Gdx.app::exit));
        panel.add(styles.options().controls(styles)).padTop(11);
    }

    private void confirm(String question, String action, Runnable accept) {
        confirming = true;
        panel.clearChildren();
        Label title = styles.title(question);
        title.setFontScale(0.54f);
        panel.add(title).padBottom(14).row();
        panel.add(styles.body("Perderás la partida actual.")).row();
        panel.add(styles.muted("Conservarás tus fichas y estrellas.")).padBottom(18).row();
        addButton("Cancelar", true, this::options);
        addButton(action, false, accept);
    }

    private void addButton(String text, boolean primary, Runnable action) {
        TextButton button = primary ? styles.primary(text) : styles.button(text);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        panel.add(button).size(272, 49).padTop(6).row();
    }

    private void close() {
        if (remove()) {
            resume.run();
        }
    }
}
