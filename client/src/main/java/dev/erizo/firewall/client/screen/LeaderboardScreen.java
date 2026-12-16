package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.community.RankedEntry;
import java.util.Optional;

/**
 * A level's weekly leaderboard; training agents carry a tag so they are never mistaken for players,
 * and the player's own row is highlighted, shown below the list when it falls outside the first page.
 */
public final class LeaderboardScreen extends StageScreen {

    private static final float NAME_WIDTH = 260f;
    private static final float SCORE_WIDTH = 100f;
    private static final float TAG_WIDTH = 140f;

    private final ScreenFlow flow;
    private final String levelName;
    private final LeaderboardPage leaderboard;

    public LeaderboardScreen(UiStyles styles, ScreenFlow flow, String levelName, LeaderboardPage leaderboard) {
        super(styles);
        this.flow = flow;
        this.levelName = levelName;
        this.leaderboard = leaderboard;
    }

    @Override
    void back() {
        flow.returnToHeadquarters();
    }

    @Override
    void build(Table column) {
        column.add(styles.title("Clasificación semanal")).padBottom(PAD * 2).row();
        column.add(styles.muted(levelName)).padBottom(PAD).row();
        Table rows = new Table();
        for (RankedEntry ranked : leaderboard.entries().content()) {
            addRow(rows, ranked);
        }
        ownEntryBelowThePage().ifPresent(own -> {
            rows.add(styles.muted("...")).left().row();
            addRow(rows, own);
        });
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        column.add(list).width(600).height(Math.min(320, rows.getPrefHeight())).padBottom(PAD * 2).row();
        column.add(button("Volver al inicio", flow::returnToHeadquarters)).width(BUTTON_WIDTH);
    }

    private Optional<RankedEntry> ownEntryBelowThePage() {
        return leaderboard.requester().filter(own -> !leaderboard.entries().content().contains(own));
    }

    private boolean isOwn(RankedEntry ranked) {
        return leaderboard.requester().filter(ranked::equals).isPresent();
    }

    private void addRow(Table rows, RankedEntry ranked) {
        Label rank = styles.body("#" + ranked.rank());
        Label name = styles.body(ranked.entry().agentName());
        Label score = styles.body(String.valueOf(ranked.entry().score()));
        if (isOwn(ranked)) {
            name.setColor(Color.GOLD);
            score.setColor(Color.GOLD);
        }
        rows.add(rank).left().padRight(PAD);
        rows.add(name).width(NAME_WIDTH).left();
        rows.add(score).width(SCORE_WIDTH).right().padRight(PAD);
        rows.add(tag(ranked)).width(TAG_WIDTH).left();
        rows.row().padTop(PAD / 4f);
    }

    private Label tag(RankedEntry ranked) {
        if (ranked.entry().trainingAgent()) {
            return styles.muted("Práctica");
        }
        if (isOwn(ranked)) {
            return styles.body("Tú");
        }
        return styles.muted(Optional.ofNullable(ranked.entry().group()).orElse(""));
    }
}
