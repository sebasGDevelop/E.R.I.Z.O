package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.defense.CallWaveCommand;
import dev.erizo.firewall.defense.ChangeTargetCommand;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.SellTowerCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.defense.UpgradeTowerCommand;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecordedCommandTest {

    private static final GridPosition SPOT = new GridPosition(4, 4);

    @Test
    void placeTower_keepsTheTowerAndPosition() {
        RecordedCommand command = RecordedCommand.placeTower(5, TowerKind.SPIKE_WALL, SPOT);

        assertThat(command.tower()).isEqualTo(TowerKind.SPIKE_WALL);
    }

    @Test
    void new_placeTowerWithoutTower_isRejected() {
        assertThatThrownBy(() -> new RecordedCommand(5, CommandType.PLACE_TOWER, SPOT, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Command at tick 5: tower is required");
    }

    @Test
    void new_upgradeWithoutPosition_isRejected() {
        assertThatThrownBy(() -> new RecordedCommand(9, CommandType.UPGRADE_TOWER, null, null, UpgradeKind.DOUBLE_SHOT, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Command at tick 9: position is required");
    }

    @Test
    void new_changeTargetWithoutStrategy_isRejected() {
        assertThatThrownBy(() -> new RecordedCommand(9, CommandType.CHANGE_TARGET, SPOT, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_detailTheTypeDoesNotUse_isDropped() {
        RecordedCommand command = new RecordedCommand(9, CommandType.SELL_TOWER, SPOT, TowerKind.HONEYPOT, null,
                TargetStrategyKind.CLOSEST);

        assertThat(command).isEqualTo(RecordedCommand.sellTower(9, SPOT));
    }

    @Test
    void callWave_needsNoPosition() {
        assertThat(RecordedCommand.callWave(40).position()).isNull();
    }

    @Test
    void new_negativeTick_isRejected() {
        assertThatThrownBy(() -> RecordedCommand.callWave(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_positionOffTheGrid_isRejected() {
        assertThatThrownBy(() -> RecordedCommand.sellTower(3, new GridPosition(12, 0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("off the 12x8 grid");
    }

    @Test
    void changeTarget_keepsTheStrategy() {
        assertThat(RecordedCommand.changeTarget(3, SPOT, TargetStrategyKind.STRONGEST).strategy())
                .isEqualTo(TargetStrategyKind.STRONGEST);
    }

    @Test
    void toMatchCommand_eachType_replaysAsTheMatchingDomainCommand() {
        assertThat(List.of(
                RecordedCommand.placeTower(5, TowerKind.SPIKE_WALL, SPOT).toMatchCommand(),
                RecordedCommand.upgradeTower(6, SPOT, UpgradeKind.DOUBLE_SHOT).toMatchCommand(),
                RecordedCommand.changeTarget(7, SPOT, TargetStrategyKind.CLOSEST).toMatchCommand(),
                RecordedCommand.sellTower(8, SPOT).toMatchCommand(),
                RecordedCommand.callWave(9).toMatchCommand()))
                .containsExactly(
                        new PlaceTowerCommand(5, TowerKind.SPIKE_WALL, SPOT),
                        new UpgradeTowerCommand(6, SPOT, UpgradeKind.DOUBLE_SHOT),
                        new ChangeTargetCommand(7, SPOT, TargetStrategyKind.CLOSEST),
                        new SellTowerCommand(8, SPOT),
                        new CallWaveCommand(9));
    }
}