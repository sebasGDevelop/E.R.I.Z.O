package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BuildSpotMarkersTest {

    private static final GridPosition FIRST_SPOT = new GridPosition(2, 0);
    private static final GridPosition SECOND_SPOT = new GridPosition(7, 2);
    private static final GridPosition PATH_TILE = new GridPosition(3, 1);

    private static final MapTrace MAP = MapTrace.of(new MapDefinition("test-grove", "Test Grove", List.of(
            "##B#########",
            "S..........N",
            "#######B####",
            "############",
            "############",
            "############",
            "############",
            "############")));

    private final BuildSpotMarkers markers = new BuildSpotMarkers(MAP.layout());
    private final DefenseMatch match = DefenseMatch.start(MAP.layout(), MAP.path());

    @Test
    void markers_freshMatch_marksEveryBuildSpot() {
        List<SpotMarker> shown = markers.markers(match, Optional.empty());

        assertThat(shown).extracting(SpotMarker::position).containsExactly(FIRST_SPOT, SECOND_SPOT);
    }

    @Test
    void markers_spotWithATower_isNotMarked() {
        match.placeTower(TowerKind.SPIKE_WALL, FIRST_SPOT);

        List<SpotMarker> shown = markers.markers(match, Optional.empty());

        assertThat(shown).extracting(SpotMarker::position).containsExactly(SECOND_SPOT);
    }

    @Test
    void markers_spotFreedBySelling_isMarkedAgain() {
        match.placeTower(TowerKind.SPIKE_WALL, FIRST_SPOT);
        match.sellTowerAt(FIRST_SPOT);

        List<SpotMarker> shown = markers.markers(match, Optional.empty());

        assertThat(shown).extracting(SpotMarker::position).containsExactly(FIRST_SPOT, SECOND_SPOT);
    }

    @Test
    void markers_pointerOverASpot_highlightsOnlyThatSpot() {
        List<SpotMarker> shown = markers.markers(match, Optional.of(SECOND_SPOT));

        assertThat(shown).containsExactly(new SpotMarker(FIRST_SPOT, false), new SpotMarker(SECOND_SPOT, true));
    }

    @Test
    void markers_pointerOverThePath_highlightsNothing() {
        List<SpotMarker> shown = markers.markers(match, Optional.of(PATH_TILE));

        assertThat(shown).noneMatch(SpotMarker::highlighted);
    }
}
