package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.EnemyKind;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HudSnapshotTest {

    private static HudSnapshot withBuildTicks(int ticks) {
        return new HudSnapshot(100, 20, 3, 8, ticks, List.of());
    }

    @Test
    void waveLabel_showsWaveOutOfTotal() {
        assertThat(withBuildTicks(0).waveLabel()).isEqualTo("Wave 3/8");
    }

    @Test
    void buildSecondsRemaining_roundsPartialSecondUp() {
        assertThat(withBuildTicks(25).buildSecondsRemaining()).isEqualTo(3);
    }

    @Test
    void buildSecondsRemaining_fullBuildTime_isThirtySeconds() {
        assertThat(withBuildTicks(300).buildSecondsRemaining()).isEqualTo(30);
    }

    @Test
    void isBuilding_withNoTicksLeft_isFalse() {
        assertThat(withBuildTicks(0).isBuilding()).isFalse();
    }

    @Test
    void nextWaveIconIds_mapsEnemyKindsToIcons() {
        HudSnapshot snapshot = new HudSnapshot(
                100, 20, 1, 8, 300, List.of(EnemyKind.WORMY, EnemyKind.BUZZ_CLOUD_MEMBER));

        assertThat(snapshot.nextWaveIconIds())
                .containsExactly("icon.enemy.wormy", "icon.enemy.buzz-cloud");
    }

    @Test
    void callOffer_withoutAnOffer_isEmpty() {
        assertThat(withBuildTicks(100).callOffer()).isEmpty();
    }

    @Test
    void callOffer_withAnOffer_carriesTheWaveAndBonus() {
        HudSnapshot snapshot = new HudSnapshot(
                100, 20, 2, 8, 100, List.of(), Optional.of(new CallOffer(3, 40)));

        assertThat(snapshot.callOffer()).contains(new CallOffer(3, 40));
    }
}
