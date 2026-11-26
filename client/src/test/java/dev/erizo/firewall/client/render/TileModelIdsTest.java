package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.TileType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TileModelIdsTest {

    @ParameterizedTest
    @EnumSource(TileType.class)
    void tileModel_hasAnIdForEveryTileType(TileType type) {
        assertThat(TileModelIds.tileModel(type)).isNotBlank();
    }

    @Test
    void tileModel_mapsPathToPathModel() {
        assertThat(TileModelIds.tileModel(TileType.PATH)).isEqualTo("tile.path");
    }

    @Test
    void tileModel_mapsNodeTileToNodeTileModel() {
        assertThat(TileModelIds.tileModel(TileType.NODE)).isEqualTo("tile.node");
    }

    @Test
    void nodeModel_isTheCentralNodeId() {
        assertThat(TileModelIds.NODE_MODEL).isEqualTo("node.central");
    }
}
