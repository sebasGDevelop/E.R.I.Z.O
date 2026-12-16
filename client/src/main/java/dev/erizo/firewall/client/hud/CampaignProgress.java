package dev.erizo.firewall.client.hud;

import com.badlogic.gdx.Preferences;
import dev.erizo.firewall.application.LevelSummary;
import dev.erizo.firewall.client.defense.CampaignDifficulty;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.defense.NodeIntegrity;
import java.util.List;

/** A win opens the next stop for all modes. Each stop keeps separate medals and records per mode. */
public final class CampaignProgress {
    private final Preferences settings;
    private final List<LevelSummary> levels;
    private CampaignDifficulty difficulty;
    private int selected;

    public CampaignProgress(Preferences settings, List<LevelSummary> levels) {
        this.settings = settings;
        this.levels = List.copyOf(levels);
        difficulty = CampaignDifficulty.HARD;
        for (var mode : CampaignDifficulty.values()) {
            if (mode.name().equals(settings.getString("mode", ""))) {
                difficulty = mode;
            }
        }
        while (selected + 1 < levels.size() && unlocked(selected + 1)) {
            selected++;
        }
    }

    public List<LevelSummary> levels() {
        return levels;
    }

    public CampaignDifficulty difficulty() {
        return difficulty;
    }

    public void changeDifficulty(CampaignDifficulty mode) {
        difficulty = mode;
        settings.putString("mode", mode.name());
        settings.flush();
    }

    public int selected() {
        return selected;
    }

    public boolean unlocked(int index) {
        return index >= 0 && index < levels.size()
                && (index == 0 || settings.getBoolean("won." + levels.get(index - 1).id(), false));
    }

    public void select(int index) {
        if (unlocked(index)) {
            selected = index;
        }
    }

    public int stars(int index) {
        return settings.getInteger(key(index, "stars"), 0);
    }

    public long best(int index) {
        return settings.getLong(key(index, "best"), 0);
    }

    public boolean won(MatchResult result) {
        return result.nodeIntegrity() > 0 && result.wavesCleared() == levels.get(selected).waveCount();
    }

    public int medals(MatchResult result) {
        if (!won(result)) {
            return 0;
        }
        return result.nodeIntegrity() == NodeIntegrity.STARTING_VALUE ? 3 : result.nodeIntegrity() >= 12 ? 2 : 1;
    }

    public void record(MatchResult result) {
        if (won(result)) {
            settings.putBoolean("won." + levels.get(selected).id(), true);
            settings.putInteger(key(selected, "stars"), Math.max(stars(selected), medals(result)));
        }
        settings.putLong(key(selected, "best"), Math.max(best(selected), result.score()));
        settings.flush();
    }

    private String key(int index, String value) {
        return value + "." + difficulty.name() + "." + levels.get(index).id();
    }
}
