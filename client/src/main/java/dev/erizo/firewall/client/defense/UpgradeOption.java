package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.client.hud.DisplayNames;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.defense.UpgradeKind;

/** One upgrade the tower menu offers: its kind, its cost and whether the match allows it now. */
public record UpgradeOption(UpgradeKind kind, int cost, boolean allowed) {

    /** The option's text: the upgrade name and cost. */
    public String label() {
        return DisplayNames.of(kind) + "  " + cost;
    }

    public String iconId() {
        return IconIds.upgradeIcon(kind);
    }
}
