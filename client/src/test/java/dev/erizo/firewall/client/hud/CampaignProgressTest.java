package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.files.FileHandle;
import dev.erizo.firewall.application.LevelSummary;
import dev.erizo.firewall.client.defense.CampaignDifficulty;
import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.defense.MatchResult;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CampaignProgressTest {
    @TempDir Path directory;

    private CampaignProgress load() {
        return new CampaignProgress(new Lwjgl3Preferences(new FileHandle(directory.resolve("player").toFile())),
                List.of(new LevelSummary("a", "A", Difficulty.EASY, 8),
                        new LevelSummary("b", "B", Difficulty.MEDIUM, 8),
                        new LevelSummary("c", "C", Difficulty.HARD, 8)));
    }

    @Test
    void lockedStagesAndALastTickLossNeverAdvanceTheCampaign() {
        var state = load();
        assertThat(state.difficulty()).isEqualTo(CampaignDifficulty.HARD);
        state.select(2);
        assertThat(state.selected()).isZero();
        state.record(new MatchResult(8, 0, 20, 4000));
        assertThat(load().unlocked(1)).isFalse();
        assertThat(load().stars(0)).isZero();
    }

    @Test
    void winsOpenOneLevelAtATimeAndKeepBestStarsAndRecordsPerMode() {
        var state = load();
        state.record(new MatchResult(8, 20, 200, 6200));
        state.record(new MatchResult(8, 9, 20, 4920));
        assertThat(load().stars(0)).isEqualTo(3);
        assertThat(load().best(0)).isEqualTo(6200);
        assertThat(load().selected()).isEqualTo(1);
        assertThat(load().unlocked(2)).isFalse();
        state.changeDifficulty(CampaignDifficulty.EXPERT);
        assertThat(load().difficulty()).isEqualTo(CampaignDifficulty.EXPERT);
        assertThat(state.stars(0)).isZero();
        assertThat(state.best(0)).isZero();
        state.select(1);
        state.record(new MatchResult(8, 12, 40, 5240));
        assertThat(load().stars(1)).isEqualTo(2);
        assertThat(load().selected()).isEqualTo(2);
        assertThat(load().unlocked(3)).isFalse();
    }
}
