package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.defense.UpgradeKind;

/** An upgrade a tower can take. */
public record UpgradeDto(String id, String name, int cost) {

    /** The upgrade's id, name and cost. */
    public static UpgradeDto from(UpgradeKind upgrade) {
        return new UpgradeDto(WireNames.of(upgrade), WireNames.titleOf(upgrade), upgrade.cost());
    }
}