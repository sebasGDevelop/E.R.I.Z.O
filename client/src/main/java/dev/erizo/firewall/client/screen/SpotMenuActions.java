package dev.erizo.firewall.client.screen;

import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import java.util.function.Consumer;

/** What the build spot menu does when the player picks a tower, an upgrade, the target strategy or sell. */
public record SpotMenuActions(
        Consumer<TowerKind> onPick,
        Consumer<UpgradeKind> onUpgrade,
        Runnable onCycleTarget,
        Runnable onSell) {
}
