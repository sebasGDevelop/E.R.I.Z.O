package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.client.defense.CampaignDifficulty;
import dev.erizo.firewall.client.hud.CampaignProgress;
import dev.erizo.firewall.defense.MatchResult;

/** Summary and direct access to the next stage, a retry, or the route. */
public final class AgentReportScreen extends StageScreen {
    private final ScreenFlow flow;
    private final MatchResult result;
    private final CampaignProgress campaign;

    public AgentReportScreen(UiStyles styles, ScreenFlow flow, MatchResult result, CampaignProgress campaign) {
        super(styles);
        this.flow = flow;
        this.result = result;
        this.campaign = campaign;
    }

    @Override
    void back() {
        flow.openCampaign();
    }

    @Override
    void build(Table column) {
        int index = campaign.selected();
        var level = campaign.levels().get(index);
        boolean won = campaign.won(result);
        styles.options().play(won ? "sfx.ui.victory" : "sfx.ui.defeat");
        boolean next = won && index + 1 < campaign.levels().size();
        String title = !won ? "Cayó el núcleo" : next ? "¡Huerta protegida!" : "¡Ruta completada!";
        column.add(styles.title(title)).row();
        String name = MapSelectScreen.levelName(level.id(), level.name());
        column.add(styles.muted(name + "   /   " + campaign.difficulty().label)).padTop(8).row();
        if (won) {
            Table stars = MapSelectScreen.stars(styles, campaign.medals(result), 54);
            for (int i = 0; i < campaign.medals(result); i++) {
                var star = stars.getChildren().get(i);
                star.setOrigin(27, 27);
                star.setScale(0.01f);
                star.addAction(Actions.sequence(Actions.delay(0.12f + i * 0.16f),
                        Actions.scaleTo(1, 1, 0.3f, Interpolation.swingOut)));
            }
            column.add(stars).padTop(12).row();
            column.add(styles.muted("Dos estrellas con 12 de vida, tres con 20")).padTop(4).row();
        }
        column.add(styles.body("Oleadas superadas  " + result.wavesCleared() + "/" + level.waveCount())).padTop(16).row();
        column.add(styles.body("Vida del núcleo  " + result.nodeIntegrity())).padTop(6).row();
        column.add(styles.body("Bits restantes  " + result.bits())).padTop(6).row();
        column.add(styles.title("Puntos  " + result.score())).padTop(12).row();
        column.add(styles.muted("Récord personal  " + campaign.best(index))).pad(8, 0, 18, 0).row();
        if (next) {
            column.add(bind(styles.primary("Siguiente nivel"), () -> {
                campaign.select(index + 1);
                flow.replay();
            })).size(294, 50).padBottom(8).row();
        }
        Table actions = new Table();
        actions.add(button("Reintentar", flow::replay)).size(157, 46).padRight(8);
        actions.add(button("Mapa de campaña", flow::openCampaign)).size(219, 46);
        column.add(actions).row();
        if (campaign.difficulty() == CampaignDifficulty.CLASSIC) {
            column.add(button("Ver clasificación", flow::advance)).size(294, 45).padTop(8);
        }
    }
}
