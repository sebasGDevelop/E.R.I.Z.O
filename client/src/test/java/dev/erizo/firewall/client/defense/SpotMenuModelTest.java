package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.EnemyId;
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
        return SpotMenuModel.forTile(MAP.layout(), match, tile, TargetStrategyKind.FIRST);
    }

    private SpotOption optionFor(TowerKind kind) {
        return menuAt(SPOT).orElseThrow().towerOptions().stream()
                .filter(option -> option.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    private BuiltTowerMenu towerMenuAt(GridPosition tile, TargetStrategyKind strategy) {
        return SpotMenuModel.forTile(MAP.layout(), match, tile, strategy).orElseThrow().builtTower().orElseThrow();
    }

    private UpgradeOption upgradeFor(UpgradeKind kind) {
        return towerMenuAt(SPOT, TargetStrategyKind.FIRST).upgrades().stream()
                .filter(option -> option.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    private void earnBits(int trojies) {
        for (int id = 1; id <= trojies; id++) {
            match.rewardDisinfect(Enemy.spawn(new EnemyId(id), EnemyKind.TROJY));
        }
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
    void forTile_freeBuildSpot_hasNoBuiltTower() {
        assertThat(menuAt(SPOT).orElseThrow().builtTower()).isEmpty();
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

    @Test
    void forTile_builtTower_opensTheTowerMenu() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).kind()).isEqualTo(TowerKind.SPIKE_WALL);
    }

    @Test
    void forTile_builtTower_offersNoTowersToBuild() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(menuAt(SPOT).orElseThrow().towerOptions()).isEmpty();
    }

    @Test
    void builtTower_listsEveryUpgradeWithItsCost() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).upgrades())
                .extracting(UpgradeOption::kind, UpgradeOption::cost)
                .containsExactly(
                        tuple(UpgradeKind.EXTENDED_RANGE, 30),
                        tuple(UpgradeKind.DOUBLE_SHOT, 50));
    }

    @Test
    void builtTower_affordableUpgrade_isAllowed() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(upgradeFor(UpgradeKind.EXTENDED_RANGE).allowed()).isTrue();
    }

    @Test
    void builtTower_unaffordableUpgrade_isNotAllowed() {
        match.placeTower(TowerKind.TRAFFIC_VALVE, SPOT);

        assertThat(upgradeFor(UpgradeKind.DOUBLE_SHOT).allowed()).isFalse();
    }

    @Test
    void builtTower_atTheUpgradeLimit_allowsNoUpgrade() {
        earnBits(4);
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);
        match.upgradeTowerAt(SPOT, UpgradeKind.EXTENDED_RANGE);
        match.upgradeTowerAt(SPOT, UpgradeKind.EXTENDED_RANGE);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).upgrades()).noneMatch(UpgradeOption::allowed);
    }

    @Test
    void builtTower_countsTheUpgradesTaken() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);
        match.upgradeTowerAt(SPOT, UpgradeKind.EXTENDED_RANGE);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).title()).isEqualTo("Spike Wall  Upgrades 1/2");
    }

    @Test
    void builtTower_rangeIncludesExtendedRange() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);
        match.upgradeTowerAt(SPOT, UpgradeKind.EXTENDED_RANGE);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).rangeTiles()).isEqualTo(3.0);
    }

    @Test
    void builtTower_showsTheTargetStrategy() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.STRONGEST).targetLabel()).isEqualTo("Target: Strongest");
    }

    @Test
    void builtTower_showsTheSellValue() {
        match.placeTower(TowerKind.SPIKE_WALL, SPOT);

        assertThat(towerMenuAt(SPOT, TargetStrategyKind.FIRST).sellLabel()).isEqualTo("Sell for 28");
    }

    @Test
    void upgradeLabel_showsNameAndCost() {
        assertThat(new UpgradeOption(UpgradeKind.DOUBLE_SHOT, 50, true).label()).isEqualTo("Double Shot  50");
    }

    @Test
    void upgradeIconId_isTheUpgradeIcon() {
        assertThat(new UpgradeOption(UpgradeKind.EXTENDED_RANGE, 30, true).iconId())
                .isEqualTo("icon.upgrade.extended-range");
    }
}
