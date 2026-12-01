package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class IconIdsTest {

    @ParameterizedTest
    @EnumSource(TowerKind.class)
    void towerIcon_hasAnIdForEveryTowerKind(TowerKind kind) {
        assertThat(IconIds.towerIcon(kind)).startsWith("icon.tower.");
    }

    @ParameterizedTest
    @EnumSource(UpgradeKind.class)
    void upgradeIcon_hasAnIdForEveryUpgrade(UpgradeKind kind) {
        assertThat(IconIds.upgradeIcon(kind)).startsWith("icon.upgrade.");
    }

    @ParameterizedTest
    @EnumSource(EnemyKind.class)
    void enemyIcon_hasAnIdForEveryEnemyKind(EnemyKind kind) {
        assertThat(IconIds.enemyIcon(kind)).startsWith("icon.enemy.");
    }
}
