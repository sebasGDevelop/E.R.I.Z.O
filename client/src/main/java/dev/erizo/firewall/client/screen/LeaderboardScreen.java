package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.RankedEntry;

/** The weekly leaderboard; built-in training agents carry a tag so they are never mistaken for players. */
public final class LeaderboardScreen extends StageScreen {

    private static final float NAME_WIDTH = 260f;
    private static final float SCORE_WIDTH = 100f;
    private static final float TAG_WIDTH = 100f;

    private final ScreenFlow flow;
    private final String levelName;
    private final Leaderboard leaderboard;

    public LeaderboardScreen(UiStyles styles, ScreenFlow flow, String levelName, Leaderboard leaderboard) {
        super(styles);
        this.flow = flow;
        this.levelName = levelName;
        this.leaderboard = leaderboard;
    }

    @Override
    void build(Table column) {
        column.add(styles.title(levelName + " - weekly leaderboard")).padBottom(PAD * 2).row();
        Table rows = new Table();
        for (RankedEntry ranked : leaderboard.ranked()) {
            addRow(rows, ranked);
        }
        column.add(rows).padBottom(PAD * 2).row();
        column.add(button("Back to Headquarters", flow::returnToHeadquarters)).width(BUTTON_WIDTH);
    }

    private void addRow(Table rows, RankedEntry ranked) {
        Label rank = styles.body("#" + ranked.rank());
        Label name = styles.body(ranked.entry().agentName());
        Label score = styles.body(String.valueOf(ranked.entry().score()));
        if (!ranked.entry().trainingAgent()) {
            name.setColor(Color.GOLD);
            score.setColor(Color.GOLD);
        }
        rows.add(rank).left().padRight(PAD);
        rows.add(name).width(NAME_WIDTH).left();
        rows.add(score).width(SCORE_WIDTH).right().padRight(PAD);
        rows.add(ranked.entry().trainingAgent() ? styles.muted("training") : styles.body("you"))
                .width(TAG_WIDTH).left();
        rows.row().padTop(PAD / 4f);
    }
}
