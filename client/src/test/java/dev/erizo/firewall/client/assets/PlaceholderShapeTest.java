package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PlaceholderShapeTest {

    @Test
    void forModelId_towerId_isCylinder() {
        assertThat(PlaceholderShape.forModelId("tower.spike-wall"))
                .isEqualTo(PlaceholderShape.CYLINDER);
    }

    @Test
    void forModelId_enemyId_isSphere() {
        assertThat(PlaceholderShape.forModelId("enemy.wormy"))
                .isEqualTo(PlaceholderShape.SPHERE);
    }

    @Test
    void forModelId_tileId_isBox() {
        assertThat(PlaceholderShape.forModelId("tile.path"))
                .isEqualTo(PlaceholderShape.BOX);
    }

    @Test
    void forModelId_nodeId_isBox() {
        assertThat(PlaceholderShape.forModelId("node.central"))
                .isEqualTo(PlaceholderShape.BOX);
    }
}
