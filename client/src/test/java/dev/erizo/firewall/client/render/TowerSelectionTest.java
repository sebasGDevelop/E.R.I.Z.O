package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.TowerId;
import org.junit.jupiter.api.Test;

class TowerSelectionTest {

    private final Tower tower =
            new Tower(new TowerId(1), TowerKind.SPIKE_WALL, new GridPosition(4, 3));

    @Test
    void of_readsTheTowerKind() {
        assertThat(TowerSelection.of(tower).kind()).isEqualTo(TowerKind.SPIKE_WALL);
    }

    @Test
    void of_readsBaseRange() {
        assertThat(TowerSelection.of(tower).rangeTiles()).isCloseTo(2.0, offset(1e-9));
    }

    @Test
    void of_reflectsExtendedRangeUpgrade() {
        tower.upgradeWith(UpgradeKind.EXTENDED_RANGE);

        assertThat(TowerSelection.of(tower).rangeTiles()).isCloseTo(3.0, offset(1e-9));
    }

    @Test
    void of_countsRemainingUpgradeSlots() {
        tower.upgradeWith(UpgradeKind.EXTENDED_RANGE);

        assertThat(TowerSelection.of(tower).upgradesRemaining()).isEqualTo(1);
    }

    @Test
    void of_readsSellRefund() {
        assertThat(TowerSelection.of(tower).sellRefund()).isEqualTo(tower.sellRefund());
    }
}
