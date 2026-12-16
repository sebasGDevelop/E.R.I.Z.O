package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import dev.erizo.firewall.client.defense.CampaignDifficulty;
import dev.erizo.firewall.client.hud.CampaignProgress;
import dev.erizo.firewall.client.hud.CollectionProgress;
import dev.erizo.firewall.client.hud.IconIds;

/** The stops sit on the bends in the illustrated road. Only completed stages open the next one. */
public final class MapSelectScreen extends StageScreen {
    private static final int[] X = {175, 518, 868};
    private static final int[] Y = {220, 144, 175};
    private static final int HEIGHT = 360;
    private static final Color GOLD = Color.valueOf("ffcb60");
    private final ScreenFlow flow;
    private final CampaignProgress campaign;
    private final CollectionProgress progress;
    private final Table terrain = new Table();
    private final Table footer = new Table();
    private int viewed;

    public MapSelectScreen(UiStyles styles, ScreenFlow flow, CampaignProgress campaign, CollectionProgress progress) {
        super(styles);
        this.flow = flow;
        this.campaign = campaign;
        this.progress = progress;
        viewed = campaign.selected();
    }

    @Override
    void back() {
        flow.returnToHeadquarters();
    }

    @Override
    void decorate(Table column) {
        column.setBackground(styles.panel(UiStyles.DARK));
        column.pad(16, 18, 20, 18);
    }

    @Override
    void build(Table column) {
        Table header = new Table();
        header.add(button("Inicio", flow::returnToHeadquarters)).size(154, 46);
        header.add(styles.title("Ruta de la cosecha")).expandX();
        TextButton tutorial = button("Tutorial", () -> {
            campaign.select(0);
            progress.setTutorialSeen(false);
            flow.advance();
        });
        tutorial.setDisabled(campaign.levels().isEmpty());
        header.add(tutorial).size(154, 46);
        column.add(header).growX().padBottom(13).row();
        column.add(terrain).size(1056, HEIGHT).row();
        column.add(footer).growX().padTop(16);
        refresh();
    }

    private void refresh() {
        terrain.clearChildren();
        footer.clearChildren();
        Image background = styles.image("icon.campaign");
        background.setSize(1056, HEIGHT);
        background.setTouchable(Touchable.disabled);
        terrain.addActor(background);
        int size = campaign.levels().size();
        if (size == 0) {
            footer.add(styles.body("Sin huertas disponibles"));
            return;
        }
        int page = viewed / X.length * X.length;
        for (int i = page; i < Math.min(page + X.length, size); i++) {
            addStop(i, i - page);
        }
        if (page > 0) {
            pageButton("<", 14, page - 1);
        }
        if (page + X.length < size) {
            pageButton(">", 992, page + X.length);
        }
        buildFooter();
    }

    private void pageButton(String text, int x, int index) {
        TextButton arrow = button(text, () -> view(index));
        arrow.setBounds(x, 155, 50, 50);
        terrain.addActor(arrow);
    }

    private void view(int index) {
        styles.options().play("sfx.ui.click");
        viewed = index;
        campaign.select(index);
        refresh();
    }

    private void addStop(int index, int slot) {
        var level = campaign.levels().get(index);
        boolean open = campaign.unlocked(index);
        boolean selected = index == viewed;
        Button stop = new Button(new Button.ButtonStyle());
        stop.setTransform(true);
        stop.setBounds(X[slot] - 85, HEIGHT - Y[slot] - 101, 170, 139);
        stop.setOrigin(85, 101);
        Image medal = styles.image("icon.medal");
        if (!open) {
            medal.setColor(Color.valueOf("90989e"));
        }
        Table middle = new Table();
        if (open) {
            Label number = styles.title(String.valueOf(index + 1));
            number.setFontScale(0.52f);
            middle.add(number).padBottom(5);
        } else {
            middle.add(styles.lockIcon()).size(31).padBottom(4);
        }
        stop.stack(medal, middle).size(76).row();
        Table sign = new Table();
        sign.setBackground(styles.panel(selected ? GOLD : Color.valueOf("173f39")));
        sign.pad(0);
        Label name = styles.accent(levelName(level.id(), level.name()));
        name.setFontScale(0.95f);
        if (selected) {
            name.setColor(Color.valueOf("432f25"));
        }
        sign.add(name).pad(5, 10, 9, 10);
        stop.add(sign).width(161).padTop(-6).row();
        Table medals = stars(styles, campaign.stars(index), 25);
        medals.setBackground(styles.panel(Color.valueOf("163d3df5")));
        medals.pad(3, 8, 6, 8);
        stop.add(medals).padTop(-4);
        stop.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                view(index);
            }
        });
        if (selected) {
            stop.addAction(Actions.forever(Actions.sequence(
                    Actions.moveBy(0, 5, 0.8f, Interpolation.sine),
                    Actions.moveBy(0, -5, 0.8f, Interpolation.sine))));
        }
        terrain.addActor(stop);
    }

    static Table stars(UiStyles styles, int count, int size) {
        Table rating = new Table();
        for (int i = 0; i < 3; i++) {
            Image star = styles.image("icon.star");
            if (i >= count) {
                star.setColor(Color.valueOf("656c74"));
            }
            rating.add(star).size(size).pad(1);
        }
        return rating;
    }

    private void buildFooter() {
        var level = campaign.levels().get(viewed);
        var mode = campaign.difficulty();
        boolean open = campaign.unlocked(viewed);
        Table info = new Table();
        info.add(styles.accent(levelName(level.id(), level.name()))).left().row();
        Label waves = styles.muted(level.waveCount() + " oleadas");
        waves.setFontScale(0.91f);
        info.add(waves).padTop(4).left();
        footer.add(styles.image(IconIds.mapThumbnail(level.id()))).size(122, 76).padRight(14);
        footer.add(info).width(155).left();
        Table selector = new Table();
        for (CampaignDifficulty option : CampaignDifficulty.values()) {
            Runnable select = () -> {
                campaign.changeDifficulty(option);
                refresh();
            };
            TextButton choice = option == mode ? bind(styles.primary(option.label), select) : button(option.label, select);
            selector.add(choice).size(139, 42).pad(0, 4, 0, 4);
        }
        String hint = switch (mode) {
            case CLASSIC -> "Oleadas originales y clasificación semanal";
            case HARD -> "Más plagas y menos bits al inicio";
            case EXPERT -> "Oleadas compactas con más refuerzos";
        };
        if (!open) {
            var previous = campaign.levels().get(viewed - 1);
            hint = "Completa «" + levelName(previous.id(), previous.name()) + "» para desbloquear";
        } else if (campaign.best(viewed) > 0) {
            hint = "Récord personal   " + campaign.best(viewed) + " puntos";
        }
        Label note = styles.muted(hint);
        note.setFontScale(0.88f);
        selector.row();
        selector.add(note).colspan(3).padTop(8);
        footer.add(selector).expandX();
        TextButton play = bind(styles.primary(open ? "Jugar" : "Bloqueado"), flow::advance);
        play.setDisabled(!open);
        footer.add(play).size(188, 60);
    }

    public static String levelName(String id, String fallback) {
        return switch (id) {
            case "treehouse-grove" -> "El huerto";
            case "root-cellar" -> "La bodega";
            case "canopy-uplink" -> "Las copas";
            default -> fallback;
        };
    }
}
