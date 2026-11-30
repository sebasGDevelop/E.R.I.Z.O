package dev.erizo.firewall.client.assets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlaceholderLookTest {

    private static final List<String> FLAT_TILES = List.of("tile.path", "tile.build", "tile.spawn", "tile.node");

    @Test
    void forModelId_towerId_isCylinder() {
        assertThat(PlaceholderLook.forModelId("tower.spike-wall").shape()).isEqualTo(PlaceholderShape.CYLINDER);
    }

    @Test
    void forModelId_enemyId_isSphere() {
        assertThat(PlaceholderLook.forModelId("enemy.wormy").shape()).isEqualTo(PlaceholderShape.SPHERE);
    }

    @Test
    void forModelId_tileId_isBox() {
        assertThat(PlaceholderLook.forModelId("tile.path").shape()).isEqualTo(PlaceholderShape.BOX);
    }

    @Test
    void forModelId_unknownTowerId_fallsBackToCylinder() {
        assertThat(PlaceholderLook.forModelId("tower.future").shape()).isEqualTo(PlaceholderShape.CYLINDER);
    }

    @Test
    void forModelId_unknownId_fallsBackToBox() {
        assertThat(PlaceholderLook.forModelId("prop.cable").shape()).isEqualTo(PlaceholderShape.BOX);
    }

    @Test
    void forModelId_tileTypes_haveDistinctColors() {
        List<Object> colors = FLAT_TILES.stream()
                .map(id -> (Object) PlaceholderLook.forModelId(id).color())
                .toList();

        assertThat(colors).doesNotHaveDuplicates();
    }

    @ParameterizedTest
    @ValueSource(strings = {"tile.path", "tile.build", "tile.spawn", "tile.node"})
    void flatTile_topSitsOnTheGround(String id) {
        PlaceholderLook look = PlaceholderLook.forModelId(id);

        assertThat(look.bottom() + look.height()).isCloseTo(0f, offset(1e-6f));
    }

    @ParameterizedTest
    @ValueSource(strings = {"tower.honeypot", "enemy.trojy", "node.central"})
    void unit_standsOnTheGround(String id) {
        assertThat(PlaceholderLook.forModelId(id).bottom()).isZero();
    }

    @Test
    void tower_fitsTheTowerHeightBudget() {
        assertThat(PlaceholderLook.forModelId("tower.scanner-lens").height()).isLessThanOrEqualTo(1.5f);
    }
}
