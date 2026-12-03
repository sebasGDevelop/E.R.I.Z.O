package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.EnemyKind;
import java.util.List;
import java.util.Optional;

/** Feeds the HUD view from the running match and the current wave progress. */
public final class HudPresenter {

    private final HudView view;
    private final int totalWaves;

    public HudPresenter(HudView view, int totalWaves) {
        this.view = view;
        this.totalWaves = totalWaves;
    }

    /** Pushes the match's bits, integrity, wave progress, next wave preview and call offer to the view. */
    public void refresh(
            DefenseMatch match,
            int waveNumber,
            int buildTicksRemaining,
            List<EnemyKind> nextWave,
            Optional<CallOffer> callOffer) {
        view.showStatus(new HudSnapshot(
                match.bits().amount(),
                match.nodeIntegrity().value(),
                waveNumber,
                totalWaves,
                buildTicksRemaining,
                nextWave.stream().distinct().toList(),
                callOffer));
    }
}
