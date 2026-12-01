package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.client.hud.DisplayNames;
import dev.erizo.firewall.client.hud.IconIds;
import dev.erizo.firewall.defense.TowerKind;

/** One tower the build spot menu offers: its kind, its cost and whether the player can afford it now. */
public record SpotOption(TowerKind kind, int cost, boolean affordable) {

    private static final String GAP = "  ";

    /** The option's text: the tower name and cost, tagged when the tower is locked. */
    public String label() {
        String text = DisplayNames.of(kind) + GAP + cost;
        return affordable ? text : text + GAP + "Locked";
    }

    public String iconId() {
        return IconIds.towerIcon(kind);
    }
}
