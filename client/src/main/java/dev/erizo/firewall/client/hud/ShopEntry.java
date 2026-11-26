package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.Bits;
import dev.erizo.firewall.defense.TowerKind;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** One tower in the shop: its cost, icon and whether the player can afford it now. */
public record ShopEntry(TowerKind kind, int cost, boolean affordable, String iconId) {

    /** The shop entries for every tower kind, in shop order, given the player's bits. */
    public static List<ShopEntry> forBits(Bits bits) {
        return Arrays.stream(TowerKind.values())
                .map(kind -> new ShopEntry(
                        kind, kind.cost(), bits.canAfford(kind.cost()), IconIds.towerIcon(kind)))
                .toList();
    }

    /** The button text: name and cost, marked locked when unaffordable so color is never the only cue. */
    public String label() {
        String text = displayName() + "  " + cost;
        return affordable ? text : text + "  (locked)";
    }

    private String displayName() {
        return Arrays.stream(kind.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }
}
