package dev.erizo.firewall.client.mission;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.WaveCleared;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionResult;
import dev.erizo.firewall.missions.MissionSchedule;
import java.util.List;
import org.junit.jupiter.api.Test;

class MissionOfferTest {

    private static final Mission INTERCEPT = new FixedMission("intercept-the-message");
    private static final Mission SEAL = new FixedMission("is-this-seal-real");

    private final MissionOffer offer = new MissionOffer(MissionSchedule.forReleaseOne(INTERCEPT, SEAL));

    @Test
    void take_beforeAnyWaveIsCleared_isEmpty() {
        assertThat(offer.take()).isEmpty();
    }

    @Test
    void take_afterWaveTwo_offersTheFirstMission() {
        offer.onWaveCleared(new WaveCleared(2));

        assertThat(offer.take()).contains(INTERCEPT);
    }

    @Test
    void take_afterWaveFive_offersTheSecondMission() {
        offer.onWaveCleared(new WaveCleared(5));

        assertThat(offer.take()).contains(SEAL);
    }

    @Test
    void take_afterAWaveWithNoMission_isEmpty() {
        offer.onWaveCleared(new WaveCleared(3));

        assertThat(offer.take()).isEmpty();
    }

    @Test
    void take_twice_offersTheMissionOnlyOnce() {
        offer.onWaveCleared(new WaveCleared(2));
        offer.take();

        assertThat(offer.take()).isEmpty();
    }

    private record FixedMission(String id) implements Mission {

        @Override
        public String prompt() {
            return "Which one?";
        }

        @Override
        public List<String> options() {
            return List.of("A", "B");
        }

        @Override
        public MissionResult evaluate(int chosenOption) {
            return MissionResult.failed(id, "Not quite.");
        }
    }
}
