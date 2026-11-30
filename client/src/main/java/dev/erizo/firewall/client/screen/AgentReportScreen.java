package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.defense.MatchResult;

/** The report after a match: how far the agent got and the score it earned. */
public final class AgentReportScreen extends StageScreen {

    private final ScreenFlow flow;
    private final MatchResult result;
    private final int totalWaves;

    public AgentReportScreen(UiStyles styles, ScreenFlow flow, MatchResult result, int totalWaves) {
        super(styles);
        this.flow = flow;
        this.result = result;
        this.totalWaves = totalWaves;
    }

    @Override
    void build(Table column) {
        column.add(styles.title(headline())).padBottom(PAD * 3).row();
        column.add(styles.body("Waves cleared: " + result.wavesCleared() + "/" + totalWaves)).pad(PAD / 3f).row();
        column.add(styles.body("Node integrity: " + result.nodeIntegrity())).pad(PAD / 3f).row();
        column.add(styles.body("Bits left: " + result.bits())).pad(PAD / 3f).row();
        column.add(styles.title("Score " + result.score())).padTop(PAD * 2).padBottom(PAD * 3).row();
        column.add(button("See the leaderboard", flow::advance)).width(BUTTON_WIDTH);
    }

    private String headline() {
        return result.wavesCleared() == totalWaves ? "Central Node secured" : "The Central Node fell";
    }
}
