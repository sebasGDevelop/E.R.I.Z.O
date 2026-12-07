package dev.erizo.firewall.application;

import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.content.WaveSource;
import java.util.List;
import java.util.stream.IntStream;

/** Two small levels with eight one-worm waves each, for tests. */
public final class FakeContent implements MapSource, WaveSource {

    public static final String EASY_MAP = "treehouse-grove";
    public static final String MEDIUM_MAP = "root-cellar";
    public static final int WAVES = 8;

    private static final List<String> ROWS = List.of(
            "S..........N",
            "BBBBBBBBBBBB",
            "############",
            "############",
            "############",
            "############",
            "############",
            "############");

    private final List<MapDefinition> maps = List.of(
            new MapDefinition(MEDIUM_MAP, "Root Cellar", Difficulty.MEDIUM, 120, MEDIUM_MAP, ROWS, List.of()),
            new MapDefinition(EASY_MAP, "Treehouse Grove", Difficulty.EASY, 100, EASY_MAP, ROWS, List.of()));

    @Override
    public List<MapDefinition> maps() {
        return maps;
    }

    @Override
    public MapDefinition map(String mapId) {
        return maps.stream().filter(map -> map.id().equals(mapId)).findFirst()
                .orElseThrow(() -> new UnknownMapException("Unknown map: " + mapId));
    }

    @Override
    public List<WaveDefinition> loadWaves(String mapId) {
        return IntStream.rangeClosed(1, WAVES)
                .mapToObj(number -> new WaveDefinition(number, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))))
                .toList();
    }
}