package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.api.web.WireNames;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.TowerStats;
import dev.erizo.firewall.defense.UpgradeKind;
import java.util.Arrays;
import java.util.List;

/** A tower that can be planted on a build spot, with its figures and upgrades. */
public record TowerDto(
        String id,
        String name,
        int cost,
        int damage,
        double rangeTiles,
        int cooldownTicks,
        int sellRefund,
        List<UpgradeDto> upgrades) {

    /** The tower's catalog entry. */
    public static TowerDto from(TowerKind tower) {
        TowerStats stats = tower.stats();
        return new TowerDto(WireNames.of(tower), WireNames.titleOf(tower), stats.cost(), stats.damage(),
                stats.rangeTiles(), stats.fireRateTicks(), stats.sellRefund(),
                Arrays.stream(UpgradeKind.values()).map(UpgradeDto::from).toList());
    }
}