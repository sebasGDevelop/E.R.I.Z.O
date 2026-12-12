package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.CommandType;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;

/** A match command as the match table stores it, with enum names and an optional tile. */
record CommandRow(int tick, String type, Integer x, Integer y, String tower, String upgrade, String strategy) {

    static CommandRow from(RecordedCommand command) {
        GridPosition position = command.position();
        return new CommandRow(command.tick(), command.type().name(),
                position == null ? null : position.x(),
                position == null ? null : position.y(),
                nameOf(command.tower()), nameOf(command.upgrade()), nameOf(command.strategy()));
    }

    RecordedCommand toCommand() {
        return new RecordedCommand(tick, CommandType.valueOf(type),
                x == null || y == null ? null : new GridPosition(x, y),
                tower == null ? null : TowerKind.valueOf(tower),
                upgrade == null ? null : UpgradeKind.valueOf(upgrade),
                strategy == null ? null : TargetStrategyKind.valueOf(strategy));
    }

    private static String nameOf(Enum<?> constant) {
        return constant == null ? null : constant.name();
    }
}
