package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.hud.FieldEntry;

/** A modal field notebook, shared by the home screen and a paused match. */
final class FieldGuide extends Table {

    private static final Color PAPER = Color.valueOf("fff2cb");
    private static final Color INK = Color.valueOf("263f35");
    private static final Color LOCKED = Color.valueOf("536262");
    private static final Color GOLD = Color.valueOf("ffc958");
    private final Table index = new Table();
    private final Table page = new Table();
    private final UiStyles styles;
    private final CollectionProgress progress;
    private final Runnable afterClose;

    FieldGuide(UiStyles styles, CollectionProgress progress, Runnable afterClose) {
        this.styles = styles;
        this.progress = progress;
        this.afterClose = afterClose;
        setFillParent(true);
        setTouchable(Touchable.enabled);
        setBackground(styles.panel(Color.valueOf("0a2327bc")));

        Table cover = new Table();
        cover.setBackground(styles.panel(Color.valueOf("173e38")));
        cover.pad(20);
        Table header = new Table();
        header.add(styles.title("Enciclopedia de la huerta")).left();
        header.add(styles.accent(progress.count() + " de " + FieldEntry.values().length + " fichas"))
                .expandX().right().padRight(22);
        TextButton back = styles.primary("Volver");
        onClick(back, this::close);
        header.add(back).size(106, 44);
        cover.add(header).colspan(2).growX().padBottom(12).row();
        cover.add(index).width(464).padRight(16);
        page.setBackground(styles.panel(PAPER));
        page.pad(18);
        cover.add(page).size(478, 452).row();
        Label controls = styles.muted("Q y E   Girar       Rueda   Zoom       Clic derecho   Cerrar menú       Esc   Volver o pausar");
        controls.setFontScale(0.83f);
        cover.add(controls).colspan(2).padTop(12);
        add(cover);
        select(FieldEntry.CRIOLLA);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            close();
        }
    }

    private void close() {
        if (remove()) {
            afterClose.run();
        }
    }

    private void select(FieldEntry selected) {
        index.clearChildren();
        section("Tubérculos", selected, FieldEntry.CRIOLLA, FieldEntry.IBIA, FieldEntry.CUBIO, FieldEntry.CHUGUA);
        section("Plagas", selected, FieldEntry.WORM, FieldEntry.BEETLE, FieldEntry.WEEVIL, FieldEntry.WASP);
        section("Mejoras y huerta", selected, FieldEntry.RANGE, FieldEntry.SHOT, FieldEntry.NEST, FieldEntry.CORE);

        page.clearChildren();
        boolean found = progress.has(selected);
        page.add(styles.image(progress.portrait(selected))).size(160).padBottom(5).row();
        Label name = styles.title(selected.name);
        name.setFontScale(0.53f);
        name.setColor(found ? GOLD : Color.LIGHT_GRAY);
        page.add(name).padBottom(6).row();
        Label ability = styles.accent(found ? selected.ability : "Por descubrir");
        ability.setColor(found ? Color.valueOf("974018") : LOCKED);
        page.add(ability).padBottom(12).row();
        Label description = styles.body(found ? selected.notes : selected.hint);
        description.setColor(INK);
        description.setWrap(true);
        description.setAlignment(Align.center);
        page.add(description).width(416).row();
        if (found) {
            Label stats = styles.body(selected.stats);
            stats.setColor(Color.valueOf("205f50"));
            stats.setFontScale(0.94f);
            page.add(stats).padTop(16);
        }
    }

    private void section(String heading, FieldEntry selected, FieldEntry... entries) {
        index.add(styles.accent(heading)).left().colspan(entries.length).padBottom(3).row();
        for (FieldEntry entry : entries) {
            boolean found = progress.has(entry);
            Button card = new Button(styles.panel(found ? Color.valueOf("286659") : LOCKED),
                    styles.panel(Color.valueOf("347963")), styles.panel(GOLD));
            card.getStyle().over = styles.panel(Color.valueOf("418273"));
            card.pad(3);
            card.add(styles.image(progress.portrait(entry))).size(68).row();
            Label label = styles.body(entry.name);
            label.setFontScale(0.77f);
            if (entry == selected) {
                label.setColor(INK);
                card.setChecked(true);
            }
            card.add(label);
            onClick(card, () -> select(entry));
            index.add(card).size(110, 103).pad(3);
        }
        index.row();
    }

    private static void onClick(Button button, Runnable action) {
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
    }
}
