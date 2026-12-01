package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import org.junit.jupiter.api.Test;

class PathPointTest {

    private final EnemyPath path = MapTrace.of(new JsonContentSource().map("treehouse-grove")).path();

    @Test
    void at_start_isTheSpawnTile() {
        assertThat(PathPoint.at(path, 0.0)).isEqualTo(new WorldPoint(0f, 0f, 1f));
    }

    @Test
    void at_halfwayBetweenTiles_isBetweenTheirCenters() {
        assertThat(PathPoint.at(path, 0.5)).isEqualTo(new WorldPoint(0.5f, 0f, 1f));
    }

    @Test
    void at_aroundACorner_followsTheTurn() {
        assertThat(PathPoint.at(path, 4.5)).isEqualTo(new WorldPoint(4f, 0f, 1.5f));
    }

    @Test
    void at_pastTheEnd_staysOnTheNode() {
        assertThat(PathPoint.at(path, 99.0)).isEqualTo(new WorldPoint(11f, 0f, 6f));
    }

    @Test
    void at_beforeTheStart_staysOnTheSpawn() {
        assertThat(PathPoint.at(path, -3.0)).isEqualTo(new WorldPoint(0f, 0f, 1f));
    }
}
