package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchQueriesTest {

    private static final GridPosition BUILD_TILE = new GridPosition(3, 2);
    private static final GridPosition PATH_TILE = new GridPosition(2, 1);
    private static final GridPosition BLOCKED_TILE = new GridPosition(0, 0);

    private static final MapTrace MAP = MapTrace.of(new MapDefinition("test-grove", "Test Grove", List.of(
            "############",
            "S..........N",
            "BBBBBBBBBBBB",
            "BBBBBBBBBBBB",
            "############",
            "############",
            "############",
            "############")));

    private final DefenseMatch match = DefenseMatch.start(MAP.layout(), MAP.path());

    @Test
    void canPlaceTower_freeAffordableBuildTile_isTrue() {
        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, BUILD_TILE)).isTrue();
    }

    @Test
    void canPlaceTower_pathTile_isFalse() {
        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, PATH_TILE)).isFalse();
    }

    @Test
    void canPlaceTower_blockedTile_isFalse() {
        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, BLOCKED_TILE)).isFalse();
    }

    @Test
    void canPlaceTower_outsideTheMap_isFalse() {
        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, new GridPosition(12, 2))).isFalse();
    }

    @Test
    void canPlaceTower_occupiedTile_isFalse() {
        match.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);

        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, BUILD_TILE)).isFalse();
    }

    @Test
    void canPlaceTower_unaffordableKind_isFalse() {
        match.placeTower(TowerKind.TRAFFIC_VALVE, BUILD_TILE);

        assertThat(match.canPlaceTower(TowerKind.TRAFFIC_VALVE, new GridPosition(3, 3))).isFalse();
    }

    @Test
    void canPlaceTower_afterTheTowerOnItIsSold_isTrue() {
        match.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);
        match.sellTowerAt(BUILD_TILE);

        assertThat(match.canPlaceTower(TowerKind.SPIKE_WALL, BUILD_TILE)).isTrue();
    }

    @Test
    void canUpgradeTowerAt_affordableUpgrade_isTrue() {
        match.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);

        assertThat(match.canUpgradeTowerAt(BUILD_TILE, UpgradeKind.EXTENDED_RANGE)).isTrue();
    }

    @Test
    void canUpgradeTowerAt_emptyTile_isFalse() {
        assertThat(match.canUpgradeTowerAt(BUILD_TILE, UpgradeKind.EXTENDED_RANGE)).isFalse();
    }

    @Test
    void canUpgradeTowerAt_unaffordableUpgrade_isFalse() {
        match.placeTower(TowerKind.TRAFFIC_VALVE, BUILD_TILE);

        assertThat(match.canUpgradeTowerAt(BUILD_TILE, UpgradeKind.DOUBLE_SHOT)).isFalse();
    }

    @Test
    void canUpgradeTowerAt_atTheUpgradeLimit_isFalse() {
        earnTrojyBounties(4);
        match.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);
        match.upgradeTowerAt(BUILD_TILE, UpgradeKind.EXTENDED_RANGE);
        match.upgradeTowerAt(BUILD_TILE, UpgradeKind.EXTENDED_RANGE);

        assertThat(match.canUpgradeTowerAt(BUILD_TILE, UpgradeKind.EXTENDED_RANGE)).isFalse();
    }

    private void earnTrojyBounties(int count) {
        for (int id = 1; id <= count; id++) {
            match.rewardDisinfect(Enemy.spawn(new EnemyId(id), EnemyKind.TROJY));
        }
    }
}
