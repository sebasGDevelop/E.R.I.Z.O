package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.Bits;
import dev.erizo.firewall.defense.TowerKind;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShopEntryTest {

    private static ShopEntry entryFor(TowerKind kind, int bits) {
        return ShopEntry.forBits(new Bits(bits)).stream()
                .filter(entry -> entry.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void forBits_listsEveryTowerKindInOrder() {
        List<ShopEntry> entries = ShopEntry.forBits(new Bits(100));

        assertThat(entries).extracting(ShopEntry::kind).containsExactly(TowerKind.values());
    }

    @Test
    void forBits_withExactCost_isAffordable() {
        assertThat(entryFor(TowerKind.SPIKE_WALL, 40).affordable()).isTrue();
    }

    @Test
    void forBits_belowCost_isNotAffordable() {
        assertThat(entryFor(TowerKind.TRAFFIC_VALVE, 69).affordable()).isFalse();
    }

    @Test
    void forBits_carriesTheTowerCost() {
        assertThat(entryFor(TowerKind.SCANNER_LENS, 0).cost()).isEqualTo(60);
    }

    @Test
    void label_whenAffordable_showsNameAndCost() {
        assertThat(entryFor(TowerKind.SPIKE_WALL, 100).label()).isEqualTo("Spike Wall  40");
    }

    @Test
    void label_whenNotAffordable_isMarkedLocked() {
        assertThat(entryFor(TowerKind.HONEYPOT, 10).label()).isEqualTo("Honeypot  50  (locked)");
    }
}
