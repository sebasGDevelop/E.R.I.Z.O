package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SpotMenuModelTest {

    private static final GridPosition SPOT = new GridPosition(2, 0);
    private static final GridPosition OTHER_SPOT = new GridPosition(7, 2);
    private static final GridPosition PATH_TILE = new GridPosition(3, 1);
    private static final GridPosition SCENERY_TILE = new GridPosition(0, 0);

    private static final MapTrace MAP = MapTrace.of(new MapDefinition("test-grove", "Test Grove", List.of(
            "##B#########",
            "S..........N",
            "#######B####",
            "############",
            "############",
            "############",
            "############",
            "############")));

    private final DefenseMatch match = DefenseMatch.start(MAP.layout(), MAP.path());

    private Optional<SpotMenuModel> menuAt(GridPosition tile) {
        return SpotMenuModel.forTile(MAP.layout(), match, tile);
    }

    private SpotOption optionFor(TowerKind kind) {
        return menuAt(SPOT).orElseThrow().towerOptions().stream()
                .filter(option -> option.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void forTile_freeBuildSpot_opensAtThatSpot() {
        assertThat(menuAt(SPOT)).map(SpotMenuModel::spot).contains(SPOT);
    }

    @Test
    void forTile_freeBuildSpot_listsEveryTowerInOrder() {
        List<TowerKind> kinds = menuAt(SPOT).orElseThrow().towerOptions().stream().map(SpotOption::kind).toList();

        assertThat(kinds).containsExactly(TowerKind.values());
    }

    @Test
    void forTile_pathTile_opensNoMenu() {
        assertThat(menuAt(PATH_TILE)).isEmpty();
    }

    @Test
    void forTile_sceneryTile_opensNoMenu() {
        assertThat(menuAt(SCENERY_TILE)).isEmpty();
    }

    @Test
    void forTile_outsideTheMap_opensNoMenu() {
        assertThat(menuAt(new GridPosition(12, 0))).isEmpty();
    }

    @Test
    void forTile_spotWithATower_opensNoBuildMenu() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(menuAt(SPOT)).isEmpty();
    }

    @Test
    void towerOptions_showEachTowerCost() {
        assertThat(optionFor(TowerKind.SCANNER_LENS).cost()).isEqualTo(TowerKind.SCANNER_LENS.cost());
    }

    @Test
    void towerOptions_withEnoughBits_isAffordable() {
        assertThat(optionFor(TowerKind.TRAFFIC_VALVE).affordable()).isTrue();
    }

    @Test
    void towerOptions_withTooFewBits_isLocked() {
        match.placeTower(TowerKind.HONEYPOT, OTHER_SPOT);

        assertThat(optionFor(TowerKind.SCANNER_LENS).affordable()).isFalse();
    }

    @Test
    void label_affordableTower_showsNameAndCost() {
        assertThat(new SpotOption(TowerKind.SPIKE_WALL, 40, true).label()).isEqualTo("Spike Wall  40");
    }

    @Test
    void label_lockedTower_isMarkedAsLocked() {
        assertThat(new SpotOption(TowerKind.SPIKE_WALL, 40, false).label()).isEqualTo("Spike Wall  40  Locked");
    }

    @Test
    void iconId_isTheTowerIcon() {
        assertThat(optionFor(TowerKind.HONEYPOT).iconId()).isEqualTo("icon.tower.honeypot");
    }
}
