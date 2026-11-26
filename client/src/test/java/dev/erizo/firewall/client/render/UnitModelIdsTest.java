package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TowerKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class UnitModelIdsTest {

    @ParameterizedTest
    @EnumSource(TowerKind.class)
    void towerModel_hasAnIdForEveryTowerKind(TowerKind kind) {
        assertThat(UnitModelIds.towerModel(kind)).isNotBlank();
    }

    @ParameterizedTest
    @EnumSource(EnemyKind.class)
    void enemyModel_hasAnIdForEveryEnemyKind(EnemyKind kind) {
        assertThat(UnitModelIds.enemyModel(kind)).isNotBlank();
    }

    @Test
    void towerModel_mapsSpikeWallToItsModel() {
        assertThat(UnitModelIds.towerModel(TowerKind.SPIKE_WALL)).isEqualTo("tower.spike-wall");
    }

    @Test
    void enemyModel_mapsBuzzCloudMemberToItsModel() {
        assertThat(UnitModelIds.enemyModel(EnemyKind.BUZZ_CLOUD_MEMBER))
                .isEqualTo("enemy.buzz-cloud-member");
    }
}
