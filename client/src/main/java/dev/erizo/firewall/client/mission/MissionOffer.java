package dev.erizo.firewall.client.mission;

import dev.erizo.firewall.defense.DomainEventListener;
import dev.erizo.firewall.defense.WaveCleared;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionSchedule;
import java.util.Optional;

/** Watches for cleared waves and holds the spy mission offered during the build time that follows. */
public final class MissionOffer implements DomainEventListener {

    private final MissionSchedule schedule;
    private Mission pending;

    public MissionOffer(MissionSchedule schedule) {
        this.schedule = schedule;
    }

    @Override
    public void onWaveCleared(WaveCleared event) {
        schedule.offeredAfterWave(event.waveNumber()).ifPresent(mission -> pending = mission);
    }

    /** Takes the offered mission, if any, so each mission is shown only once. */
    public Optional<Mission> take() {
        Optional<Mission> offered = Optional.ofNullable(pending);
        pending = null;
        return offered;
    }
}
