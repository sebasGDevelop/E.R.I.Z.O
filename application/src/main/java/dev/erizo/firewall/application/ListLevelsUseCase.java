package dev.erizo.firewall.application;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveSource;
import java.util.Comparator;
import java.util.List;

/** Lists the playable levels in difficulty order, with the wave count each one needs for its card. */
public final class ListLevelsUseCase {

    private final MapSource maps;
    private final WaveSource waves;

    public ListLevelsUseCase(MapSource maps, WaveSource waves) {
        this.maps = maps;
        this.waves = waves;
    }

    /** Every level, easiest first, with its name, difficulty and wave count. */
    public List<LevelSummary> list() {
        return maps.maps().stream()
                .sorted(Comparator.comparing(MapDefinition::difficulty))
                .map(this::summarize)
                .toList();
    }

    private LevelSummary summarize(MapDefinition map) {
        return new LevelSummary(map.id(), map.name(), map.difficulty(), waves.loadWaves(map.id()).size());
    }
}
