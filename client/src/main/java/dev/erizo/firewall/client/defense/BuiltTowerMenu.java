package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.client.hud.DisplayNames;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import java.util.Arrays;
import java.util.List;

/** What the menu on a built tower shows: its upgrades, target strategy, sell value and range. */
public record BuiltTowerMenu(
        TowerKind kind,
        double rangeTiles,
        int upgradeCount,
        List<UpgradeOption> upgrades,
        TargetStrategyKind strategy,
        int sellValue) {

    public BuiltTowerMenu {
        upgrades = List.copyOf(upgrades);
    }

    /** The menu for a placed tower, marking the upgrades the match does not allow right now. */
    public static BuiltTowerMenu of(Tower tower, DefenseMatch match, TargetStrategyKind strategy) {
        List<UpgradeOption> upgrades = Arrays.stream(UpgradeKind.values())
                .map(upgrade -> new UpgradeOption(upgrade, upgrade.cost(),
                        match.canUpgradeTowerAt(tower.position(), upgrade)))
                .toList();
        return new BuiltTowerMenu(tower.kind(), tower.rangeTiles(), tower.upgradeCount(), upgrades, strategy,
                tower.sellRefund());
    }

    /** The tower name and how many of its upgrade slots are taken. */
    public String title() {
        return DisplayNames.of(kind) + "  Upgrades " + upgradeCount + "/" + Tower.MAX_UPGRADES;
    }

    public String targetLabel() {
        return "Target: " + DisplayNames.of(strategy);
    }

    public String sellLabel() {
        return "Sell for " + sellValue;
    }
}
