package dev.erizo.firewall.community;

import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MatchCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;

/** A player command as a submitted match stores it, holding only the details its type needs. */
public record RecordedCommand(
        int tick,
        CommandType type,
        GridPosition position,
        TowerKind tower,
        UpgradeKind upgrade,
        TargetStrategyKind strategy) {

    public RecordedCommand {
        if (tick < 0) {
            throw new IllegalArgumentException("Command tick cannot be negative");
        }
        if (type == null) {
            throw new IllegalArgumentException("Command at tick " + tick + ": type is required");
        }
        position = required(type.needsPosition(), position, tick, "position");
        tower = required(type.needsTower(), tower, tick, "tower");
        upgrade = required(type.needsUpgrade(), upgrade, tick, "upgrade");
        strategy = required(type.needsStrategy(), strategy, tick, "strategy");
        if (position != null && !onTheGrid(position)) {
            throw new IllegalArgumentException("Command at tick " + tick + ": position (" + position.x() + ", "
                    + position.y() + ") is off the " + MapLayout.WIDTH + "x" + MapLayout.HEIGHT + " grid");
        }
    }

    /** The domain command this record replays as. */
    public MatchCommand toMatchCommand() {
        return type.replayed(this);
    }

    /** Plants a tower of the given kind on a tile. */
    public static RecordedCommand placeTower(int tick, TowerKind tower, GridPosition position) {
        return new RecordedCommand(tick, CommandType.PLACE_TOWER, position, tower, null, null);
    }

    /** Upgrades the tower on a tile. */
    public static RecordedCommand upgradeTower(int tick, GridPosition position, UpgradeKind upgrade) {
        return new RecordedCommand(tick, CommandType.UPGRADE_TOWER, position, null, upgrade, null);
    }

    /** Sells the tower on a tile. */
    public static RecordedCommand sellTower(int tick, GridPosition position) {
        return new RecordedCommand(tick, CommandType.SELL_TOWER, position, null, null, null);
    }

    /** Changes the target strategy of the tower on a tile. */
    public static RecordedCommand changeTarget(int tick, GridPosition position, TargetStrategyKind strategy) {
        return new RecordedCommand(tick, CommandType.CHANGE_TARGET, position, null, null, strategy);
    }

    /** Calls the next wave early. */
    public static RecordedCommand callWave(int tick) {
        return new RecordedCommand(tick, CommandType.CALL_WAVE, null, null, null, null);
    }

    private static <T> T required(boolean needed, T value, int tick, String detail) {
        if (needed && value == null) {
            throw new IllegalArgumentException("Command at tick " + tick + ": " + detail + " is required");
        }
        return needed ? value : null;
    }

    private static boolean onTheGrid(GridPosition position) {
        return position.x() >= 0 && position.x() < MapLayout.WIDTH
                && position.y() >= 0 && position.y() < MapLayout.HEIGHT;
    }
}
