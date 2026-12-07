package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.RequestFields;
import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.community.CommandType;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;

/** One player command at a tick, as a match submission carries it. */
public record CommandDto(Integer tick, String type, CommandPayloadDto payload) {

    private static final CommandPayloadDto NO_PAYLOAD = new CommandPayloadDto(null, null, null, null, null);

    /** The command as the match stores it, rejecting an unknown type or a missing detail. */
    public RecordedCommand toCommand() {
        CommandType commandType = WireNames.parseCamelCase(CommandType.class, type, "command type");
        CommandPayloadDto details = payload == null ? NO_PAYLOAD : payload;
        return new RecordedCommand(
                RequestFields.required(tick, "command tick"),
                commandType,
                positionOf(details),
                details.tower() == null ? null : WireNames.parse(TowerKind.class, details.tower(), "tower"),
                details.upgrade() == null ? null : WireNames.parse(UpgradeKind.class, details.upgrade(), "upgrade"),
                details.strategy() == null ? null
                        : WireNames.parse(TargetStrategyKind.class, details.strategy(), "strategy"));
    }

    private static GridPosition positionOf(CommandPayloadDto details) {
        if (details.x() == null || details.y() == null) {
            return null;
        }
        return new GridPosition(details.x(), details.y());
    }
}
