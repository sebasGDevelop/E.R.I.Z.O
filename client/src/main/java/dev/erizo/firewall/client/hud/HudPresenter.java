package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.EnemyKind;
import java.util.List;

/** Feeds the HUD view from the running match and the current wave progress. */
public final class HudPresenter {

    private final HudView view;
    private final int totalWaves;

    public HudPresenter(HudView view, int totalWaves) {
        this.view = view;
        this.totalWaves = totalWaves;
    }

    /** Pushes the match's bits, integrity, wave progress and next wave preview to the view. */
    public void refresh(DefenseMatch match, int waveNumber, int buildTicksRemaining, List<EnemyKind> nextWave) {
        view.showStatus(new HudSnapshot(
                match.bits().amount(),
                match.nodeIntegrity().value(),
                waveNumber,
                totalWaves,
                buildTicksRemaining,
                nextWave.stream().distinct().toList()));
    }
}
